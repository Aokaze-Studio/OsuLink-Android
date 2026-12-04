/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.repository

import android.text.Html
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.SkinDetail
import net.aokaze.osulink.data.model.SkinDto
import okhttp3.OkHttpClient
import okhttp3.Request

class SkinRepository(
    private val client: OkHttpClient,
    private val json: Json,
) {

    suspend fun getSkins(force: Boolean = false): List<SkinDto> = withContext(Dispatchers.IO) {
        if (!force) {
            DataCache.get<List<SkinDto>>(DataCache.skins())?.let { return@withContext it }
        }

        val request = Request.Builder()
            .url(CATALOG_URL)
            .header("User-Agent", USER_AGENT)
            .build()

        val html = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Gagal memuat katalog skin (${response.code})")
            }
            response.body?.string().orEmpty()
        }

        val skins = parseCatalog(html)
        if (skins.isEmpty()) throw IOException("Katalog skin kosong")
        DataCache.set(DataCache.skins(), skins)
        skins
    }

    suspend fun getSkinDetail(skin: SkinDto): SkinDetail = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(skin.detailUrl)
            .header("User-Agent", USER_AGENT)
            .build()

        val html = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Gagal memuat detail skin (${response.code})")
            }
            response.body?.string().orEmpty()
        }

        parseDetail(html, skin)
    }

    private fun parseCatalog(html: String): List<SkinDto> {
        val marker = "window.__SKINS__="
        val markerIndex = html.indexOf(marker)
        if (markerIndex < 0) throw IOException("Data katalog skin tidak ditemukan")

        val jsonStart = markerIndex + marker.length
        val jsonEnd = html.indexOf("</script>", jsonStart)
        if (jsonEnd < 0) throw IOException("Data katalog skin tidak lengkap")

        val payload = html.substring(jsonStart, jsonEnd)
            .trim()
            .removeSuffix(";")

        return json.decodeFromString<List<SkinDto>>(payload)
            .filter { it.slug.isNotBlank() && it.name.isNotBlank() }
    }

    private fun parseDetail(html: String, skin: SkinDto): SkinDetail {
        val cleanHtml = html
            .replace(Regex("(?is)<script.*?</script>"), " ")
            .replace(Regex("(?is)<style.*?</style>"), " ")
        val text = Html.fromHtml(cleanHtml, Html.FROM_HTML_MODE_LEGACY).toString()
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

        fun after(label: String): String? {
            val index = lines.indexOfFirst { it.equals(label, ignoreCase = true) }
            return lines.getOrNull(index + 1)
        }

        val rawModes = after("Modes")
        val modes = rawModes
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.ifEmpty { null }
            ?: skin.modes

        val downloadUrl = Regex("""https?://[^\s"'<>]+\.(?:osk|zip)""", RegexOption.IGNORE_CASE)
            .find(html)
            ?.value
            ?.replace("&amp;", "&")

        val ogImage = Regex("""property=["']og:image["']\s+content=["']([^"']+)["']""")
            .find(html)
            ?.groupValues
            ?.getOrNull(1)

        fun decodeHtml(value: String?): String? = value
            ?.let { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY).toString() }
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val metaDescription = Regex(
            """<meta\s+name=["']description["']\s+content=["']([^"']*)["']""",
            RegexOption.IGNORE_CASE,
        ).find(html)?.groupValues?.getOrNull(1)

        val forumTitle = Regex(
            """Forum title:\s*([^<]+)""",
            RegexOption.IGNORE_CASE,
        ).find(html)?.groupValues?.getOrNull(1)

        val creatorHref = Regex(
            """<div\s+class=["']k["']>Creator</div>\s*<div\s+class=["']v["']>\s*<a\s+href=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE,
        ).find(html)?.groupValues?.getOrNull(1)

        val creatorUrl = (creatorHref ?: skin.authorSlug?.let { "/author/$it/" })
            ?.let { href ->
                if (href.startsWith("http", ignoreCase = true)) href
                else "https://osuskins.org${href.removePrefix("/").let { "/$it" }}"
            }

        val paletteBlock = Regex(
            """<span\s+class=["']palbig["']>(.*?)</span>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
        ).find(html)?.groupValues?.getOrNull(1)
        val comboColors = paletteBlock
            ?.let { block ->
                Regex(
                    """background:rgb\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)""",
                    RegexOption.IGNORE_CASE,
                ).findAll(block)
                    .map { match ->
                        val (r, g, b) = match.destructured
                        String.format(
                            Locale.US,
                            "#%02X%02X%02X",
                            r.toInt().coerceIn(0, 255),
                            g.toInt().coerceIn(0, 255),
                            b.toInt().coerceIn(0, 255),
                        )
                    }
                    .distinct()
                    .toList()
            }
            .orEmpty()

        val downloadHost = downloadUrl
            ?.substringAfter("://", "")
            ?.substringBefore('/')
            ?.takeIf { it.isNotBlank() }

        val linkChecked = Regex(
            """checked\s+(\d{4}-\d{2}-\d{2})""",
            RegexOption.IGNORE_CASE,
        ).find(html)?.groupValues?.getOrNull(1)

        return SkinDetail(
            summary = skin,
            creator = after("Creator")?.takeIf { it.isNotBlank() } ?: skin.author,
            modes = modes,
            uses = skin.uses,
            downloadSize = after("Download size"),
            iniVersion = after("skin.ini version"),
            fileCount = after("Files in archive"),
            hasHdAssets = text.contains("HD (@2x) assets", ignoreCase = true),
            hasHitsounds = text.contains("custom hitsounds", ignoreCase = true),
            hasCustomCursor = text.contains("custom cursor", ignoreCase = true),
            hasCursorTrail = text.contains("cursor trail", ignoreCase = true),
            previewUrl = skin.previewUrl ?: ogImage,
            downloadUrl = downloadUrl,
            creatorUrl = creatorUrl,
            forumTitle = decodeHtml(forumTitle),
            description = decodeHtml(metaDescription),
            downloadHost = downloadHost,
            linkChecked = linkChecked,
            comboColors = comboColors,
        )
    }

    private companion object {
        const val CATALOG_URL = "https://osuskins.org/"
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36"
    }
}
