/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.bridge

import android.content.Context
import android.os.Build
import android.os.SystemClock
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Locale
import java.util.UUID
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import net.aokaze.osulink.R

data class DiscoveredBridge(
    val deviceId: String,
    val name: String,
    val host: String,
    val port: Int,
    val fingerprint: String,
    val version: String,
    val os: String = "",
)

class LinkClient(private val context: Context) {

    private val identityPrefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    val deviceId: String = identityPrefs.getString(KEY_DEVICE_ID, null)
        ?: UUID.randomUUID().toString().replace("-", "").also { generated ->
            identityPrefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        }

    val deviceName: String = (Build.MODEL ?: "").trim().ifBlank { "Android" }

    @Volatile
    private var activeSocket: SSLSocket? = null

    fun cancelPairing() {
        val socket = activeSocket
        activeSocket = null
        runCatching { socket?.close() }
    }

    suspend fun discover(timeoutMillis: Long = 2200L): List<DiscoveredBridge> =
        withContext(Dispatchers.IO) {
            val found = linkedMapOf<String, DiscoveredBridge>()
            val probe = buildJsonObject {
                put("type", "osulink.discover")
                put("version", LINK_VERSION)
            }.toString().toByteArray()

            DatagramSocket().use { socket ->
                runCatching { socket.broadcast = true }
                socket.soTimeout = DISCOVERY_POLL_MS
                val targets = broadcastAddresses()
                val deadline = SystemClock.elapsedRealtime() + timeoutMillis
                val buffer = ByteArray(8192)
                val packet = DatagramPacket(buffer, buffer.size)

                while (SystemClock.elapsedRealtime() < deadline) {
                    targets.forEach { address ->
                        runCatching {
                            socket.send(DatagramPacket(probe, probe.size, address, LINK_PORT))
                        }
                    }

                    packet.length = buffer.size
                    try {
                        socket.receive(packet)
                    } catch (_: SocketTimeoutException) {
                        continue
                    } catch (_: Exception) {
                        break
                    }

                    val root = parsePacket(
                        String(packet.data, packet.offset, packet.length, Charsets.UTF_8),
                    ) ?: continue
                    if (root["type"]?.jsonPrimitive?.contentOrNull != "osulink.identity") continue
                    val body = root["body"]?.jsonObject ?: continue
                    val id = body["deviceId"]?.jsonPrimitive?.contentOrNull ?: continue
                    val host = packet.address?.hostAddress ?: continue
                    val name = body["deviceName"]?.jsonPrimitive?.contentOrNull
                        ?: body["bridgeName"]?.jsonPrimitive?.contentOrNull
                        ?: context.getString(R.string.osulink_bridge_default_name)
                    val port = body["tcpPort"]?.jsonPrimitive?.intOrNull ?: LINK_PORT
                    val fingerprint = body["fingerprint"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val version = body["bridgeVersion"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val os = body["os"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    found[id] = DiscoveredBridge(
                        deviceId = id,
                        name = name,
                        host = host,
                        port = port,
                        fingerprint = fingerprint,
                        version = version,
                        os = os,
                    )
                }
            }

            found.values.sortedBy { it.name.lowercase(Locale.US) }
        }

    suspend fun pair(
        target: DiscoveredBridge,
        pin: String,
    ): Result<PairedBridge> = withContext(Dispatchers.IO) {
        runCatching {
            val nonce = randomHex(16)
            val timestamp = (System.currentTimeMillis() / 1000).toString()
            val (socket, fingerprint) = openTls(target.host, target.port, null)
            activeSocket = socket

            try {
                socket.soTimeout = PAIRING_TIMEOUT_MS.toInt()
                val writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
                val reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))

                send(writer, hello(target.deviceId, linkToken = null))
                send(
                    writer,
                    buildJsonObject {
                        put("type", "osulink.pair.request")
                        put("version", LINK_VERSION)
                        put("body", buildJsonObject {
                            put("deviceId", deviceId)
                            put("deviceName", deviceName)
                            put("deviceType", "phone")
                            put("code", pin)
                            put("nonce", nonce)
                            put("timestamp", timestamp)
                        })
                    },
                )

                var accepted = false
                var rejected = false
                var bridgeConfig: JsonObject? = null
                val deadline = SystemClock.elapsedRealtime() + PAIRING_TIMEOUT_MS

                while (SystemClock.elapsedRealtime() < deadline) {
                    val packet = readPacket(reader) ?: break
                    when (packet["type"]?.jsonPrimitive?.contentOrNull) {
                        "osulink.pair.response" -> {
                            val body = packet["body"]?.jsonObject
                            accepted = body?.get("accepted")?.jsonPrimitive?.booleanOrNull == true
                            if (!accepted) {
                                rejected = true
                                break
                            }
                        }
                        "osulink.bridge" -> {
                            bridgeConfig = packet["body"]?.jsonObject
                        }
                        "osulink.error" -> {
                            val body = packet["body"]?.jsonObject
                            val code = body?.get("code")?.jsonPrimitive?.contentOrNull
                            val message = body?.get("message")?.jsonPrimitive?.contentOrNull
                            error(
                                if (code == "bad_pin") {
                                    "bad_pin"
                                } else {
                                    message ?: context.getString(R.string.osulink_pairing_rejected)
                                },
                            )
                        }
                    }
                    if (accepted && bridgeConfig != null) break
                }

                if (!accepted) {
                    error(if (rejected) "rejected" else "pairing_timeout")
                }
                val config = bridgeConfig ?: error(context.getString(R.string.osulink_bridge_config_missing))

                val bridge = PairedBridge(
                    host = target.host,
                    port = config["port"]?.jsonPrimitive?.intOrNull ?: DEFAULT_HTTP_PORT,
                    token = config["token"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    name = config["name"]?.jsonPrimitive?.contentOrNull
                        ?: target.name,
                    version = config["version"]?.jsonPrimitive?.contentOrNull ?: target.version,
                    os = config["os"]?.jsonPrimitive?.contentOrNull ?: target.os,
                    deviceId = target.deviceId,
                    fingerprint = fingerprint,
                    linkToken = config["linkToken"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                )
                if (bridge.token.isBlank()) error(context.getString(R.string.osulink_bridge_token_missing))
                bridge
            } finally {
                activeSocket = null
                runCatching { socket.close() }
            }
        }
    }

    suspend fun testLink(bridge: PairedBridge): Boolean = withContext(Dispatchers.IO) {
        if (!bridge.hasLink || bridge.linkToken.isBlank()) return@withContext false
        runCatching {
            val (socket, _) = openTls(bridge.host, LINK_PORT, bridge.fingerprint)
            socket.use {
                it.soTimeout = READ_TIMEOUT_MS.toInt()
                val writer = BufferedWriter(OutputStreamWriter(it.outputStream, Charsets.UTF_8))
                val reader = BufferedReader(InputStreamReader(it.inputStream, Charsets.UTF_8))
                send(writer, hello(bridge.deviceId, bridge.linkToken))
                val packet = readPacket(reader) ?: return@use false
                if (packet["type"]?.jsonPrimitive?.contentOrNull != "osulink.hello") return@use false
                packet["body"]?.jsonObject
                    ?.get("paired")?.jsonPrimitive?.booleanOrNull == true
            }
        }.getOrDefault(false)
    }

    suspend fun unpair(bridge: PairedBridge): Boolean = withContext(Dispatchers.IO) {
        if (!bridge.hasLink || bridge.linkToken.isBlank()) return@withContext false
        runCatching {
            val (socket, _) = openTls(bridge.host, LINK_PORT, bridge.fingerprint)
            socket.use {
                it.soTimeout = READ_TIMEOUT_MS.toInt()
                val writer = BufferedWriter(OutputStreamWriter(it.outputStream, Charsets.UTF_8))
                val reader = BufferedReader(InputStreamReader(it.inputStream, Charsets.UTF_8))
                send(writer, hello(bridge.deviceId, bridge.linkToken))
                val helloPacket = readPacket(reader) ?: return@use false
                if (helloPacket["type"]?.jsonPrimitive?.contentOrNull != "osulink.hello") {
                    return@use false
                }
                val paired = helloPacket["body"]?.jsonObject
                    ?.get("paired")?.jsonPrimitive?.booleanOrNull == true
                if (!paired) return@use true

                send(
                    writer,
                    buildJsonObject {
                        put("type", "osulink.unpair")
                        put("version", LINK_VERSION)
                        put("body", buildJsonObject { put("deviceId", deviceId) })
                    },
                )
                val result = readPacket(reader) ?: return@use false
                result["type"]?.jsonPrimitive?.contentOrNull == "osulink.unpair.result"
            }
        }.getOrDefault(false)
    }

    private fun hello(targetDeviceId: String, linkToken: String?): JsonObject =
        buildJsonObject {
            put("type", "osulink.hello")
            put("version", LINK_VERSION)
            put("body", buildJsonObject {
                put("deviceId", deviceId)
                put("deviceName", deviceName)
                put("deviceType", "phone")
                put("protocolVersion", LINK_VERSION)
                put("targetDeviceId", targetDeviceId)
                if (!linkToken.isNullOrBlank()) put("linkToken", linkToken)
            })
        }

    private fun openTls(host: String, port: Int, pinned: String?): Pair<SSLSocket, String> {
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, arrayOf<TrustManager>(AcceptAllTrustManager), SecureRandom())

        val socket = sslContext.socketFactory.createSocket() as SSLSocket
        socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS.toInt())
        socket.soTimeout = HANDSHAKE_TIMEOUT_MS.toInt()
        val protocols = socket.supportedProtocols
            .filter { it == "TLSv1.3" || it == "TLSv1.2" }
        if (protocols.isNotEmpty()) {
            socket.enabledProtocols = protocols.toTypedArray()
        }

        try {
            socket.startHandshake()
        } catch (error: Exception) {
            runCatching { socket.close() }
            throw IllegalStateException(context.getString(R.string.osulink_tls_failed, error.message), error)
        }

        val certificate = socket.session.peerCertificates
            .firstOrNull() as? X509Certificate
            ?: run {
                runCatching { socket.close() }
                error(context.getString(R.string.osulink_certificate_missing))
            }
        val fingerprint = sha256Hex(certificate.encoded)

        if (!pinned.isNullOrBlank() && !fingerprint.equals(pinned, ignoreCase = true)) {
            runCatching { socket.close() }
            error(context.getString(R.string.osulink_certificate_changed))
        }

        return socket to fingerprint
    }

    private fun readPacket(reader: BufferedReader): JsonObject? {
        val line = reader.readLine() ?: return null
        if (line.length > MAX_PACKET_CHARS) error(context.getString(R.string.osulink_packet_too_large))
        return parsePacket(line)
    }

    private fun parsePacket(raw: String): JsonObject? =
        runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull()

    private fun send(writer: BufferedWriter, packet: JsonObject) {
        writer.write(packet.toString())
        writer.write("\n")
        writer.flush()
    }

    private fun broadcastAddresses(): List<InetAddress> {
        val addresses = linkedSetOf<InetAddress>()
        runCatching { addresses += InetAddress.getByName("255.255.255.255") }
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching
            while (interfaces.hasMoreElements()) {
                val network = interfaces.nextElement()
                if (!network.isUp || network.isLoopback) continue
                network.interfaceAddresses.forEach { address ->
                    address.broadcast?.let { addresses += it }
                }
            }
        }
        return addresses.toList()
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }

    private fun randomHex(size: Int): String {
        val bytes = ByteArray(size)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
    }

    private companion object {
        const val LINK_PORT = 47822
        const val DEFAULT_HTTP_PORT = 47821
        const val LINK_VERSION = 1
        const val DISCOVERY_POLL_MS = 300
        const val CONNECT_TIMEOUT_MS = 6000L
        const val HANDSHAKE_TIMEOUT_MS = 8000L
        const val READ_TIMEOUT_MS = 8000L
        const val PAIRING_TIMEOUT_MS = 95_000L
        const val MAX_PACKET_CHARS = 256 * 1024
        const val PREFS = "osulink_link_identity"
        const val KEY_DEVICE_ID = "device_id"
    }
}

private object AcceptAllTrustManager : X509TrustManager {
    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}
