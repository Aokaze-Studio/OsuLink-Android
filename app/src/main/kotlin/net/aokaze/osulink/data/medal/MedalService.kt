/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.medal

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

@Serializable
data class MedalData(
    val slug: String = "",
    val name: String = "",
    val grouping: String = "Unknown",
    val mode: String? = null,
    val file: String = "",
    @SerialName("medal_name") val medalName: String = "",
    val description: String = "",
    @SerialName("achievement_id") val achievementId: JsonElement? = null,
) {
    val achievementIdInt: Int?
        get() = when (val v = achievementId) {
            is JsonPrimitive -> v.intOrNull ?: v.content.toIntOrNull()
            else -> null
        }

    val localAssetPath: String get() = "medals/$grouping/$file"
    val localAssetPathBySlug: String get() = "medals/$grouping/$slug.png"
    val displayName: String get() = if (medalName.isNotEmpty()) medalName else name
}

data class MedalDisplay(
    val medal: MedalData,
    val achieved: Boolean,
    val achievedAt: String? = null,
)

@Serializable
private data class MedalGrouping(
    @SerialName("id") val id: JsonElement? = null,
    val category: String = "",
    val map: String = "All-Medal.json",
)

object MedalService {
    private const val INDEX_PATH = "medals/Medals.json"

    private val json = Json { ignoreUnknownKeys = true }
    private val medalsBySlug = LinkedHashMap<String, MedalData>()
    private val medalsByGrouping = LinkedHashMap<String, List<MedalData>>()
    private var groupings: List<MedalGrouping> = emptyList()
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            groupings = loadIndex(context)
            for (grouping in groupings) {
                loadJson(context, grouping)
            }
            initialized = true
        }
        MedalAssets.preloadAll(context, medalsBySlug.values.map { it.localAssetPath })
    }

    private fun loadIndex(context: Context): List<MedalGrouping> = runCatching {
        val raw = context.assets.open(INDEX_PATH).bufferedReader().use { it.readText() }
        json.decodeFromString<List<MedalGrouping>>(raw)
    }.getOrDefault(emptyList())

    private fun loadJson(context: Context, grouping: MedalGrouping) {
        val path = "medals/${grouping.category}/${grouping.map}"
        val raw = runCatching {
            context.assets.open(path).bufferedReader().use { it.readText() }
        }.getOrNull() ?: return
        val list = runCatching {
            json.decodeFromString<List<MedalData>>(raw)
        }.getOrNull() ?: return
        medalsByGrouping[grouping.category] = list
        for (m in list) {
            medalsBySlug[m.slug] = m
        }
    }

    fun bySlug(slug: String): MedalData? = medalsBySlug[slug]
    fun byAchievementId(id: Int): MedalData? = medalsBySlug.values.firstOrNull { it.achievementIdInt == id }
    fun byGrouping(grouping: String): List<MedalData> = medalsByGrouping[grouping] ?: emptyList()

    val allMedals: List<MedalData> get() = medalsBySlug.values.toList()
    val isReady: Boolean get() = initialized
    val count: Int get() = medalsBySlug.size

    fun buildGroupedMedalDisplay(
        achievedIds: Set<Int>,
        achievedSlugs: Set<String>,
        achievedAtById: Map<Int, String>,
    ): List<Pair<String, List<MedalDisplay>>> = groupings.mapNotNull { grouping ->
        val medals = medalsByGrouping[grouping.category] ?: return@mapNotNull null
        grouping.category to medals.map { m ->
            val achieved = (m.achievementIdInt?.let { achievedIds.contains(it) } == true) ||
                (m.slug.isNotEmpty() && achievedSlugs.contains(m.slug))
            MedalDisplay(
                medal = m,
                achieved = achieved,
                achievedAt = if (achieved) m.achievementIdInt?.let { achievedAtById[it] } else null,
            )
        }
    }

    fun buildAllMedalDisplay(
        achievedIds: Set<Int>,
        achievedSlugs: Set<String>,
        achievedAtById: Map<Int, String>,
    ): List<MedalDisplay> = allMedals.map { m ->
        val achieved = (m.achievementIdInt?.let { achievedIds.contains(it) } == true) ||
            (m.slug.isNotEmpty() && achievedSlugs.contains(m.slug))
        MedalDisplay(
            medal = m,
            achieved = achieved,
            achievedAt = if (achieved) m.achievementIdInt?.let { achievedAtById[it] } else null,
        )
    }
}
