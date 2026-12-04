/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.skills

import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.widget.SignatureRenderer
import okhttp3.OkHttpClient
import okhttp3.Request

object SkillsFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"

    private data class CacheEntry(val data: SignatureRenderer.SkillsData, val expiry: Long)
    private val cache = HashMap<String, CacheEntry>()
    private const val CACHE_TTL_MS = 30 * 60 * 1000L
    private val ORDER = listOf("stamina", "tenacity", "agility", "accuracy", "precision", "reaction", "memory")

    suspend fun fetch(username: String): SignatureRenderer.SkillsData? = withContext(Dispatchers.IO) {
        val safeName = username.trim().replace(" ", "%20")
        if (safeName.isEmpty()) return@withContext null

        val now = System.currentTimeMillis()
        val cached = cache[safeName]
        if (cached != null && now < cached.expiry) return@withContext cached.data
        val url = Links.skillsUser(safeName)
        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .get()
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                resp.body?.string() ?: return@runCatching null
            }

            val values = Regex("""<output class="skillValue">\s*([0-9,]+)\s*</output>""")
                .findAll(body)
                .map { it.groupValues[1].replace(",", "").toInt() }
                .toList()
            if (values.size < ORDER.size) return@runCatching null

            val tags = Regex("""userRankTitle[^>]*>\s*([^<]+?)\s*<""")
                .findAll(body)
                .map { it.groupValues[1].trim() }
                .filter { it.isNotEmpty() }
                .toList()

            fun skill(i: Int): SignatureRenderer.SkillValue {
                val value = values[i]
                return SignatureRenderer.SkillValue(
                    value = value,
                    percent = min(value / 1000f * 100f, 100f),
                )
            }

            val result = SignatureRenderer.SkillsData(
                stamina = skill(0),
                tenacity = skill(1),
                agility = skill(2),
                accuracy = skill(3),
                precision = skill(4),
                reaction = skill(5),
                memory = skill(6),
                tags = tags,
            )

            cache[safeName] = CacheEntry(result, System.currentTimeMillis() + CACHE_TTL_MS)
            result
        }.getOrNull()
    }
}
