/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.UpdateFeatures

import android.content.Context
import android.content.pm.PackageInfo
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class UpdateInfo(
    val remoteVerCode: Int,
    val remoteVerName: String,
    val downloadUrl: String = UpdateEnv.storePageUrl,
)

object UpdateChecker {

    private const val KEY_CACHED_CODE = "cached_ver_code"
    private const val KEY_CACHED_NAME = "cached_ver_name"
    private const val KEY_CACHED_DOWNLOAD_URL = "cached_download_url"
    private const val KEY_LAST_CHECKED_MS = "last_checked_ms"

    private val assetVersionCode = Regex("-([0-9]+)\\.apk$", RegexOption.IGNORE_CASE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun packageName(context: Context): String = UpdateEnv.packageName ?: context.packageName

    private fun packageInfo(context: Context): PackageInfo =
        context.packageManager.getPackageInfo(context.packageName, 0)

    fun installedVerCode(context: Context): Int =
        runCatching { packageInfo(context).versionCode }.getOrDefault(0)

    fun installedVerName(context: Context): String =
        runCatching { packageInfo(context).versionName.orEmpty() }.getOrDefault("")

    fun loadCachedInfo(context: Context): UpdateInfo? {
        val installedCode = installedVerCode(context)
        val installedName = installedVerName(context)
        val prefs = context.getSharedPreferences(UpdateEnv.prefsName, Context.MODE_PRIVATE)
        val code = prefs.getInt(KEY_CACHED_CODE, 0)
        val name = prefs.getString(KEY_CACHED_NAME, null)
        val downloadUrl = prefs.getString(KEY_CACHED_DOWNLOAD_URL, null)
            ?.takeIf { it.isNotBlank() }
            ?: UpdateEnv.storePageUrl

        if (name.isNullOrEmpty()) return null

        val newer = if (code > 0 && installedCode > 0) {
            code > installedCode
        } else {
            isNewerVersion(name, installedName)
        }

        return if (newer) UpdateInfo(code, name, downloadUrl) else null
    }

    suspend fun check(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        val installedCode = installedVerCode(context)
        val installedName = installedVerName(context)
        val prefs = context.getSharedPreferences(UpdateEnv.prefsName, Context.MODE_PRIVATE)

        loadCachedInfo(context)?.let { return@withContext it }

        val now = System.currentTimeMillis()
        val lastChecked = prefs.getLong(KEY_LAST_CHECKED_MS, 0L)

        if (lastChecked > 0L && now - lastChecked < UpdateEnv.checkIntervalMs) {
            return@withContext null
        }

        runCatching {
            val req = Request.Builder()
                .url(UpdateEnv.releasesApiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "OsuLink-Android")
                .get()
                .build()

            val resp = client.newCall(req).execute()
            try {
                if (!resp.isSuccessful) {
                    prefs.edit().putLong(KEY_LAST_CHECKED_MS, now).apply()
                    return@runCatching null
                }

                val body = resp.body?.string() ?: return@runCatching null
                val release = JSONObject(body)

                val remoteName = normalizeVersion(release.optString("tag_name", ""))
                if (remoteName.isEmpty()) return@runCatching null

                var remoteCode = 0
                val assets = release.optJSONArray("assets")
                if (assets != null) {
                    for (index in 0 until assets.length()) {
                        val assetName = assets.optJSONObject(index)
                            ?.optString("name", "")
                            .orEmpty()
                        if (!assetName.endsWith(".apk", ignoreCase = true)) continue
                        val parsed = assetVersionCode
                            .find(assetName)
                            ?.groupValues
                            ?.getOrNull(1)
                            ?.toIntOrNull()
                        if (parsed != null && parsed > remoteCode) remoteCode = parsed
                    }
                }

                val newer = if (remoteCode > 0 && installedCode > 0) {
                    remoteCode > installedCode
                } else {
                    isNewerVersion(remoteName, installedName)
                }

                prefs.edit().putLong(KEY_LAST_CHECKED_MS, now).apply()

                if (!newer) {
                    prefs.edit()
                        .remove(KEY_CACHED_CODE)
                        .remove(KEY_CACHED_NAME)
                        .remove(KEY_CACHED_DOWNLOAD_URL)
                        .apply()
                    return@runCatching null
                }

                val downloadUrl = UpdateEnv.storePageUrl

                prefs.edit()
                    .putInt(KEY_CACHED_CODE, remoteCode)
                    .putString(KEY_CACHED_NAME, remoteName)
                    .putString(KEY_CACHED_DOWNLOAD_URL, downloadUrl)
                    .apply()

                UpdateInfo(remoteCode, remoteName, downloadUrl)
            } finally {
                resp.close()
            }
        }.getOrNull()
    }

    private fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    private fun isNewerVersion(remote: String, installed: String): Boolean {
        val remoteParts = versionParts(remote) ?: return false
        val installedParts = versionParts(installed) ?: return remote.isNotBlank()

        for (index in 0 until maxOf(remoteParts.size, installedParts.size)) {
            val remotePart = remoteParts.getOrElse(index) { 0 }
            val installedPart = installedParts.getOrElse(index) { 0 }
            if (remotePart != installedPart) return remotePart > installedPart
        }
        return false
    }

    private fun versionParts(raw: String): List<Int>? {
        val core = normalizeVersion(raw).substringBefore('-').substringBefore('+')
        if (core.isBlank()) return null
        return core.split('.').map { part -> part.toIntOrNull() ?: return null }
    }
}
