/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.bridge

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PairedBridge(
    val host: String,
    val port: Int,
    val token: String,
    val name: String,
    val deviceId: String = "",
    val fingerprint: String = "",
    val linkToken: String = "",
    val version: String = "",
    val os: String = "",
) {
    val baseUrl: String get() = "http://$host:$port"
    val key: String get() = deviceId.ifBlank { "$host:$port" }
    val hasLink: Boolean get() = deviceId.isNotBlank() && fingerprint.isNotBlank()
}

class PairingStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(): List<PairedBridge> {
        val stored = prefs.getString(KEY_BRIDGES, null)
        if (stored != null) return decode(stored)

        val legacy = legacyBridge() ?: return emptyList()
        write(listOf(legacy), legacy.key)
        prefs.edit()
            .remove(KEY_HOST)
            .remove(KEY_PORT)
            .remove(KEY_TOKEN)
            .remove(KEY_NAME)
            .remove(KEY_DEVICE_ID)
            .remove(KEY_FINGERPRINT)
            .remove(KEY_LINK_TOKEN)
            .apply()
        return listOf(legacy)
    }

    fun current(): PairedBridge? {
        val bridges = all()
        if (bridges.isEmpty()) return null
        val active = prefs.getString(KEY_ACTIVE, null)
        return bridges.firstOrNull { it.key == active } ?: bridges.first()
    }

    fun save(bridge: PairedBridge) {
        val bridges = all()
            .filterNot { saved ->
                saved.key == bridge.key ||
                    (saved.host == bridge.host && saved.port == bridge.port)
            }
            .toMutableList()
        bridges.add(bridge)
        write(bridges, bridge.key)
    }

    fun select(key: String) {
        if (all().any { it.key == key }) {
            prefs.edit().putString(KEY_ACTIVE, key).apply()
        }
    }

    fun remove(key: String) {
        val bridges = all()
        val remaining = bridges.filterNot { it.key == key }
        val active = prefs.getString(KEY_ACTIVE, null)
        val nextActive = when {
            active != key -> active
            else -> remaining.firstOrNull()?.key
        }
        write(remaining, nextActive)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun write(bridges: List<PairedBridge>, activeKey: String?) {
        val array = JSONArray()
        bridges.forEach { bridge ->
            array.put(
                JSONObject().apply {
                    put("host", bridge.host)
                    put("port", bridge.port)
                    put("token", bridge.token)
                    put("name", bridge.name)
                    put("deviceId", bridge.deviceId)
                    put("fingerprint", bridge.fingerprint)
                    put("linkToken", bridge.linkToken)
                    put("version", bridge.version)
                    put("os", bridge.os)
                },
            )
        }
        prefs.edit()
            .putString(KEY_BRIDGES, array.toString())
            .putString(KEY_ACTIVE, activeKey.orEmpty())
            .apply()
    }

    private fun decode(raw: String): List<PairedBridge> {
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val obj = array.optJSONObject(index) ?: continue
                val host = obj.optString("host").trim()
                val port = obj.optInt("port", 0)
                val token = obj.optString("token").trim()
                if (host.isBlank() || port !in 1..65535 || token.isBlank()) continue
                add(
                    PairedBridge(
                        host = host,
                        port = port,
                        token = token,
                        name = obj.optString("name").ifBlank { host },
                        deviceId = obj.optString("deviceId"),
                        fingerprint = obj.optString("fingerprint"),
                        linkToken = obj.optString("linkToken"),
                        version = obj.optString("version"),
                        os = obj.optString("os"),
                    ),
                )
            }
        }
    }

    private fun legacyBridge(): PairedBridge? {
        val host = prefs.getString(KEY_HOST, null) ?: return null
        val port = prefs.getInt(KEY_PORT, 0)
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        if (host.isBlank() || port <= 0 || token.isBlank()) return null
        return PairedBridge(
            host = host,
            port = port,
            token = token,
            name = prefs.getString(KEY_NAME, null) ?: host,
            deviceId = prefs.getString(KEY_DEVICE_ID, null).orEmpty(),
            fingerprint = prefs.getString(KEY_FINGERPRINT, null).orEmpty(),
            linkToken = prefs.getString(KEY_LINK_TOKEN, null).orEmpty(),
            version = prefs.getString(KEY_VERSION, null).orEmpty(),
            os = prefs.getString(KEY_OS, null).orEmpty(),
        )
    }

    private companion object {
        const val PREFS = "osulink_bridge_pairing"
        const val KEY_BRIDGES = "bridges"
        const val KEY_ACTIVE = "active"
        const val KEY_HOST = "host"
        const val KEY_PORT = "port"
        const val KEY_TOKEN = "token"
        const val KEY_NAME = "name"
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_FINGERPRINT = "fingerprint"
        const val KEY_LINK_TOKEN = "link_token"
        const val KEY_VERSION = "version"
        const val KEY_OS = "os"
    }
}
