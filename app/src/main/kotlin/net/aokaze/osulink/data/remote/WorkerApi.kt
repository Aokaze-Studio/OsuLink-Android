/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.remote

import kotlinx.serialization.Serializable
import net.aokaze.osulink.data.model.TokenResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WorkerApi {

    @POST("auth/token")
    suspend fun getToken(
        @Body body: Map<String, String>,
    ): TokenResponse

    @POST("auth/code")
    suspend fun exchangeCode(
        @Body body: Map<String, String>,
    ): TokenResponse

    @POST("auth/refresh")
    suspend fun refreshAccessToken(
        @Body body: Map<String, String>,
    ): TokenResponse

    @GET("auth/config")
    suspend fun getConfig(): WorkerConfig
}

@Serializable
data class WorkerConfig(
    val client_id: String = "",
)
