/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.repository

import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.FavouriteBody
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.data.model.NewsPostDto
import net.aokaze.osulink.data.model.RankingEntryDto
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.data.remote.OsuApi

class ContentRepository(private val osuApi: OsuApi) {
    suspend fun getNews(): List<NewsPostDto> = osuApi.getNews().newsPosts

    suspend fun getUserScores(
        userId: Int,
        type: String,
        limit: Int = 100,
        offset: Int = 0,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<ScoreDto> = cachedList(cacheKey, force) {
        osuApi.getUserScores(userId, type, limit = limit, offset = offset)
    }

    suspend fun getLatestPassedScore(userId: Int): ScoreDto? {
        val scores = osuApi.getUserScores(
            userId, "recent",
            limit = 50,
        )
        return latestPlayedScore(scores)
    }

    fun latestPlayedScore(scores: List<ScoreDto>): ScoreDto? = scores.firstOrNull {
        (it.passed ?: true) && it.rank?.uppercase() != "F"
    }

    suspend fun getMostPlayed(
        userId: Int,
        limit: Int = 100,
        offset: Int = 0,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<MostPlayedBeatmapDto> = cachedList(cacheKey, force) {
        osuApi.getMostPlayed(userId, limit = limit, offset = offset)
    }

    suspend fun getFavourites(
        userId: Int,
        limit: Int = 100,
        offset: Int = 0,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<BeatmapsetDto> = cachedList(cacheKey, force) {
        osuApi.getFavourites(userId, limit = limit, offset = offset)
    }

    suspend fun getRankings(
        mode: String,
        type: String,
        page: Int,
        country: String?,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<RankingEntryDto> {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            return DataCache.get(cacheKey) ?: emptyList()
        }
        val response = osuApi.getRankings(mode, type, page = page, country = country)
        if (cacheKey != null) DataCache.set(cacheKey, response.ranking)
        return response.ranking
    }

    suspend fun getUser(userId: Int, cacheKey: String? = null, force: Boolean = false): UserDto {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            return DataCache.get(cacheKey) ?: osuApi.getUser(userId)
        }
        val user = osuApi.getUser(userId)
        if (cacheKey != null) DataCache.set(cacheKey, user)
        return user
    }

    suspend fun getUserByMode(userId: Int, mode: String): UserDto =
        osuApi.getUserByMode(userId, mode)

    suspend fun getUserByUsername(username: String): UserDto =
        osuApi.getUserByUsername(username)

    suspend fun getBeatmapset(
        beatmapsetId: Int,
        cacheKey: String? = null,
        force: Boolean = false,
    ): BeatmapsetDto {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            return DataCache.get(cacheKey) ?: osuApi.getBeatmapset(beatmapsetId)
        }
        val bms = osuApi.getBeatmapset(beatmapsetId)
        if (cacheKey != null) DataCache.set(cacheKey, bms)
        return bms
    }

    suspend fun getBeatmapScores(
        beatmapId: Int,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<ScoreDto> {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            return DataCache.get(cacheKey) ?: emptyList()
        }
        val scores = osuApi.getBeatmapScores(beatmapId).scores
        if (cacheKey != null) DataCache.set(cacheKey, scores)
        return scores
    }

    suspend fun getUserBeatmapScore(
        beatmapId: Int,
        userId: Int,
        cacheKey: String? = null,
        force: Boolean = false,
    ): UserBeatmapScore? {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            DataCache.get<UserBeatmapScore>(cacheKey)?.let { return it }
        }
        val result = runCatching {
            osuApi.getUserBeatmapScore(beatmapId, userId)?.let { response ->
                UserBeatmapScore(position = response.position, score = response.score)
            }
        }.getOrNull()
        if (cacheKey != null && result != null) DataCache.set(cacheKey, result)
        return result
    }

    suspend fun searchUsers(query: String): List<UserDto> =
        osuApi.searchUsers(q = query).user?.data ?: emptyList()

    suspend fun searchBeatmapsets(
        query: String,
        limit: Int = 100,
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<BeatmapsetDto> {
        if (!force && cacheKey != null && DataCache.has(cacheKey)) {
            DataCache.get<List<BeatmapsetDto>>(cacheKey)?.let { return it }
        }

        val items = osuApi.searchBeatmapsets(
            mapOf(
                "q" to query,
                "limit" to limit.toString(),
                "sort" to "relevance_desc",
            ),
        ).beatmapsets
        if (cacheKey != null) DataCache.set(cacheKey, items)
        return items
    }

    suspend fun discoverBeatmapsetsPage(
        sort: String,
        limit: Int = 20,
        cursor: String? = null,
        cacheKey: String? = null,
        force: Boolean = false,
    ): BeatmapsetPage {
        val useCache = cursor == null && cacheKey != null
        if (useCache && !force && DataCache.has(cacheKey!!)) {
            DataCache.get<BeatmapsetPage>(cacheKey)?.let { return it }
        }

        val query = buildMap {
            put("sort", sort)
            put("s", "ranked")
            put("limit", limit.toString())
            if (cursor != null) put("cursor_string", cursor)
        }

        val response = osuApi.searchBeatmapsets(query)
        val page = BeatmapsetPage(
            items = response.beatmapsets,
            nextCursor = response.cursorString,
        )
        if (useCache) DataCache.set(cacheKey!!, page)
        return page
    }

    @Suppress("unused")
    suspend fun addFavourite(beatmapsetId: Int) {
        osuApi.addFavourite(beatmapsetId, FavouriteBody(beatmapsetId))
    }

    @Suppress("unused")
    suspend fun getMyFavourites(
        cacheKey: String? = null,
        force: Boolean = false,
    ): List<BeatmapsetDto> = cachedList(cacheKey, force) {
        osuApi.getMyFavourites()
    }

    private suspend fun <T> cachedList(
        key: String?,
        force: Boolean,
        loader: suspend () -> List<T>,
    ): List<T> {
        if (!force && key != null && DataCache.has(key)) {
            return DataCache.get(key) ?: emptyList()
        }
        val result = loader()
        if (key != null) DataCache.set(key, result)
        return result
    }
}

data class UserBeatmapScore(
    val position: Int?,
    val score: ScoreDto?,
)

data class BeatmapsetPage(
    val items: List<BeatmapsetDto>,
    val nextCursor: String?,
)
