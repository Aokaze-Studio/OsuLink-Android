/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.local

object DataCache {

    private const val MAX_ENTRIES = 160

    private val data = object : LinkedHashMap<String, Any>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Any>?): Boolean =
            size > MAX_ENTRIES
    }

    @Synchronized
    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): T? = data[key] as? T

    @Synchronized
    fun set(key: String, value: Any) {
        data[key] = value
    }

    @Synchronized
    fun has(key: String): Boolean = data.containsKey(key)

    @Synchronized
    fun invalidate(key: String) {
        data.remove(key)
    }

    @Synchronized
    fun clear() = data.clear()

    fun recentScores(userId: Int) = "recentScores:$userId"
    fun mostPlayed(userId: Int) = "mostPlayed:$userId"
    fun favourites(userId: Int) = "favourites:$userId"
    fun rankings(mode: String, type: String, page: Int, country: String?) = "rankings:$mode:$type:$page:${country ?: "all"}"
    fun profile(userId: Int) = "profile:$userId"
    fun bestScores(userId: Int) = "bestScores:$userId"
    fun mostPlayedBeatmaps(userId: Int) = "mostPlayedBeatmaps:$userId"
    fun beatmapset(beatmapsetId: Int) = "beatmapset:$beatmapsetId"
    fun beatmapScores(beatmapId: Int) = "beatmapScores:$beatmapId"
    fun userBeatmapScore(beatmapId: Int, userId: Int) = "userBeatmapScore:$beatmapId:$userId"
    fun discoverBeatmaps(sort: String) = "discoverBeatmaps:$sort"
    fun beatmapSearch(query: String) = "beatmapSearch:${query.trim().lowercase()}"
    fun skins() = "skins"
}
