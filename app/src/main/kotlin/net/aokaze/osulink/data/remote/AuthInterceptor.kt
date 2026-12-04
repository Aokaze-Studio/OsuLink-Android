/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.remote

import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.aokaze.osulink.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException

class AuthInterceptor(
    private val tokenStore: TokenStore,
    private val workerApi: WorkerApi,
    private val onSessionExpired: () -> Unit,
) : Interceptor {

    private val refreshLock = Mutex()
    private var inFlight: Deferred<Boolean?>? = null
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(HEADER_RETRIED) != null) {
            return chain.proceed(request)
        }

        val token = tokenStore.accessToken
        val authRequest = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }

        val response = chain.proceed(authRequest)

        if (response.code == 401) {
            if (token == null) return response

            val outcome = runBlocking { refreshOnce() }
            return when (outcome) {
                true -> {
                    response.close()
                    val retryRequest = request.newBuilder()
                        .header("Authorization", "Bearer ${tokenStore.accessToken}")
                        .header(HEADER_RETRIED, "true")
                        .build()
                    chain.proceed(retryRequest)
                }

                null -> {
                    response.close()
                    throw IOException("Gagal refresh token karena masalah jaringan (sementara).")
                }

                false -> {
                    tokenStore.clear()
                    onSessionExpired()
                    response
                }
            }
        }
        return response
    }

    private suspend fun refreshOnce(): Boolean? = refreshLock.withLock {
        val current = inFlight
        if (current != null) return@withLock current.await()
        val deferred = CoroutineScope(Dispatchers.IO).async { doRefresh() }
        inFlight = deferred
        try {
            deferred.await()
        } finally {
            inFlight = null
        }
    }

    private suspend fun doRefresh(): Boolean? {
        val refreshToken = tokenStore.refreshToken
        if (refreshToken.isNullOrEmpty()) return false

        return try {
            val res = workerApi.refreshAccessToken(
                mapOf("refresh_token" to refreshToken),
            )
            tokenStore.saveTokens(res.accessToken, res.refreshToken, res.expiresIn)
            true
        } catch (e: HttpException) {
            if (e.code() == 429 || e.code() >= 500) null else false
        } catch (e: IOException) {
            null
        }
    }

    companion object {
        const val HEADER_RETRIED = "X-Retried"
    }
}
