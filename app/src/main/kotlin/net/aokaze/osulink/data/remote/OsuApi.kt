/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.remote

import net.aokaze.osulink.data.model.BeatmapDto
import net.aokaze.osulink.data.model.BeatmapScoresResponse
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.BeatmapsetSearchResponse
import net.aokaze.osulink.data.model.FavouriteBody
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.data.model.NewsListingDto
import net.aokaze.osulink.data.model.RankingsResponse
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.data.model.SearchResponse
import net.aokaze.osulink.data.model.UserBeatmapScoreResponse
import net.aokaze.osulink.data.model.UserDto
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface OsuApi {
    @GET("me")
    suspend fun getMe(): UserDto

    @GET("news")
    suspend fun getNews(): NewsListingDto

    @GET("users/{userId}")
    suspend fun getUser(@Path("userId") userId: Int): UserDto

    @GET("users/{userId}/{mode}")
    suspend fun getUserByMode(
        @Path("userId") userId: Int,
        @Path("mode") mode: String,
    ): UserDto

    @GET("users/@{username}")
    suspend fun getUserByUsername(@Path("username") username: String): UserDto

    @GET("users/{userId}/scores/{type}")
    suspend fun getUserScores(
        @Path("userId") userId: Int,
        @Path("type") type: String,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
        @Query("mode") mode: String? = null,
        @Query("include_fails") includeFails: Boolean? = null,
    ): List<ScoreDto>

    @GET("friends")
    suspend fun getFriends(): List<UserDto>
    @GET("rankings/{mode}/{type}")
    suspend fun getRankings(
        @Path("mode") mode: String,
        @Path("type") type: String,
        @Query("page") page: Int? = null,
        @Query("country") country: String? = null,
    ): RankingsResponse

    @GET("beatmaps/{beatmapId}")
    suspend fun getBeatmap(@Path("beatmapId") beatmapId: Int): BeatmapDto

    @GET("beatmapsets/{beatmapsetId}")
    suspend fun getBeatmapset(@Path("beatmapsetId") beatmapsetId: Int): BeatmapsetDto

    @GET("beatmapsets/search")
    suspend fun searchBeatmapsets(@QueryMap query: Map<String, String>): BeatmapsetSearchResponse

    @GET("beatmaps/{beatmapId}/scores")
    suspend fun getBeatmapScores(@Path("beatmapId") beatmapId: Int): BeatmapScoresResponse

    @GET("search")
    suspend fun searchUsers(
        @Query("mode") mode: String = "user",
        @Query("q") q: String,
    ): SearchResponse

    @GET("users/{userId}/beatmapsets/most_played")
    suspend fun getMostPlayed(
        @Path("userId") userId: Int,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
    ): List<MostPlayedBeatmapDto>

    @GET("users/{userId}/beatmapsets/favourite")
    suspend fun getFavourites(
        @Path("userId") userId: Int,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
    ): List<BeatmapsetDto>

    @GET("beatmaps/{beatmapId}/scores/users/{userId}")
    suspend fun getUserBeatmapScore(
        @Path("beatmapId") beatmapId: Int,
        @Path("userId") userId: Int,
    ): UserBeatmapScoreResponse?

    @POST("beatmapsets/{beatmapsetId}/favourites")
    suspend fun addFavourite(
        @Path("beatmapsetId") beatmapsetId: Int,
        @retrofit2.http.Body body: FavouriteBody,
    )

    @GET("me/beatmapset-favourites")
    suspend fun getMyFavourites(): List<BeatmapsetDto>
}
