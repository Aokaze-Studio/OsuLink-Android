/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.bridge

import android.content.Context
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.data.local.TokenStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class BridgeRepository(
    context: Context,
    @Suppress("UNUSED_PARAMETER") tokenStore: TokenStore,
    private val deviceId: String = "",
    private val linkClient: LinkClient? = null,
) {
    private val pairingStore = PairingStore(context)
    private val _pairings = MutableStateFlow(pairingStore.all())
    val pairings: StateFlow<List<PairedBridge>> = _pairings.asStateFlow()
    private val _pairing = MutableStateFlow(pairingStore.current())
    val pairing: StateFlow<PairedBridge?> = _pairing.asStateFlow()

    private val _online = MutableStateFlow<Boolean?>(null)
    val online: StateFlow<Boolean?> = _online.asStateFlow()

    private val monitorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val statusMutex = Mutex()
    private var monitorJob: Job? = null

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .apply { if (deviceId.isNotBlank()) header("X-OsuLink-Device", deviceId) }
                .build()
            chain.proceed(request)
        }
        .build()

    fun current(): PairedBridge? = _pairing.value

    fun select(bridge: PairedBridge) {
        pairingStore.select(bridge.key)
        refreshPairings()
        refreshStatusNow()
    }

    fun remove(bridge: PairedBridge) {
        pairingStore.remove(bridge.key)
        refreshPairings()
        refreshStatusNow()

        monitorScope.launch { runCatching { linkClient?.unpair(bridge) } }
    }

    fun unpair() {
        val active = current()
        if (active != null) {
            remove(active)
        } else {
            pairingStore.clear()
            refreshPairings()
        }
    }

    private fun refreshPairings() {
        _pairings.value = pairingStore.all()
        _pairing.value = pairingStore.current()
    }

    fun adopt(bridge: PairedBridge) {
        pairingStore.save(bridge)
        refreshPairings()
        refreshStatusNow()
    }

    fun startMonitoring() {
        if (monitorJob?.isActive == true) return
        monitorJob = monitorScope.launch {
            while (isActive) {
                statusMutex.withLock {
                    val bridge = current()
                    _online.value = if (bridge == null) null else testConnection()
                }
                delay(ONLINE_POLL_MS)
            }
        }
    }

    private fun refreshStatusNow() {
        monitorScope.launch {
            statusMutex.withLock {
                val bridge = current()
                _online.value = if (bridge == null) null else testConnection()
            }
        }
    }

    private class BridgeHttpException(val code: Int, message: String) : IOException(message)

    private fun ping(bridge: PairedBridge): BridgePingDto {
        val request = Request.Builder()
            .url("${bridge.baseUrl}/api/v1/ping")
            .header("Authorization", "Bearer ${bridge.token}")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw BridgeHttpException(response.code, "HTTP ${response.code}: ${errorMessage(body)}")
            }
            return json.decodeFromString<BridgePingDto>(body)
        }
    }

    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        val bridge = current() ?: return@withContext false
        runCatching {
            val ping = ping(bridge)
            if (ping.ok) {
                val updated = bridge.copy(
                    name = ping.name.ifBlank { bridge.name },
                    version = ping.version.ifBlank { bridge.version },
                    os = ping.os.ifBlank { bridge.os },
                )
                if (updated != bridge) {
                    pairingStore.save(updated)
                    refreshPairings()
                }
            }
            ping.ok
        }.getOrElse { error ->

            if (error is BridgeHttpException && error.code in FORBIDDEN_CODES) {
                pairingStore.remove(bridge.key)
                refreshPairings()
            }
            false
        }
    }

    fun downloadSources(beatmapsetId: Int): List<String> =
        Links.beatmapDownloadMirrors.map { it(beatmapsetId) }

    suspend fun enqueueDownload(
        bridge: PairedBridge,
        beatmapsetId: Int,
        beatmapId: Int?,
        mode: String?,
        title: String?,
        artist: String?,
        downloadUrl: String,
        fallbackUrls: List<String> = emptyList(),
        kind: String = "beatmap",
    ): BridgeJobDto = withContext(Dispatchers.IO) {
        val payload = BridgeDownloadRequest(
            beatmapsetId = beatmapsetId,
            beatmapId = beatmapId,
            mode = mode,
            title = title,
            artist = artist,
            downloadUrl = downloadUrl,
            fallbackUrls = fallbackUrls,
            kind = kind,
        )

        val body = json.encodeToString(BridgeDownloadRequest.serializer(), payload)
            .toRequestBody(jsonMedia)
        val request = Request.Builder()
            .url("${bridge.baseUrl}/api/v1/downloads")
            .header("Authorization", "Bearer ${bridge.token}")
            .post(body)
            .build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("Bridge menolak download: ${errorMessage(text)}")
            }
            json.decodeFromString<BridgeJobDto>(text)
        }
    }

    suspend fun getJob(bridge: PairedBridge, jobId: String): BridgeJobDto =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("${bridge.baseUrl}/api/v1/downloads/$jobId")
                .header("Authorization", "Bearer ${bridge.token}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Gagal membaca progres: ${errorMessage(text)}")
                }
                json.decodeFromString<BridgeJobDto>(text)
            }
        }

    suspend fun importJob(bridge: PairedBridge, jobId: String): BridgeImportResponse =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("${bridge.baseUrl}/api/v1/downloads/$jobId/import")
                .header("Authorization", "Bearer ${bridge.token}")
                .post("".toRequestBody(jsonMedia))
                .build()
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                val parsed = runCatching {
                    json.decodeFromString<BridgeImportResponse>(text)
                }.getOrNull()
                if (!response.isSuccessful) {
                    throw IOException(
                        parsed?.error ?: "Impor gagal: ${errorMessage(text)}",
                    )
                }
                parsed ?: BridgeImportResponse(ok = true, message = "Impor dimulai")
            }
        }

    private fun errorMessage(body: String): String {
        val parsed = runCatching {
            json.decodeFromString<BridgeImportResponse>(body).error
        }.getOrNull()
        return parsed?.takeIf { it.isNotBlank() } ?: body.take(200)
    }

    private companion object {
        const val ONLINE_POLL_MS = 3_000L
        val FORBIDDEN_CODES = setOf(401, 403)
    }
}
