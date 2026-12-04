/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.repository

import android.util.Log
import java.io.IOException
import kotlinx.serialization.json.Json
import net.aokaze.osulink.data.local.TokenStore
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.data.remote.OsuApi
import net.aokaze.osulink.data.remote.WorkerApi
import retrofit2.HttpException

class AuthRepository(
    private val tokenStore: TokenStore,
    private val workerApi: WorkerApi,
    private val osuApi: OsuApi,
) {

    private val cacheJson = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    val cachedUser: UserDto?
        get() = tokenStore.cachedUserJson?.let { raw ->
            runCatching { cacheJson.decodeFromString<UserDto>(raw) }.getOrNull()
        }

    companion object {
        private const val TAG = "AuthRepository"
        const val KEY_USER_IDENTIFIER = "osu_user_identifier"
    }

    suspend fun loginWithCredentials(identifier: String): String {
        val existing = tokenStore.accessToken
        val expiry = tokenStore.tokenExpiry?.toLongOrNull() ?: 0L
        if (existing != null && tokenStore.refreshToken == null && expiry - System.currentTimeMillis() > 60_000L) {
            return existing
        }
        val result = workerApi.getToken(mapOf("identifier" to identifier))
        tokenStore.saveTokens(result.accessToken, null, result.expiresIn)
        return result.accessToken
    }

    suspend fun loginWithCode(
        code: String,
        redirectUri: String,
        codeVerifier: String?,
    ) {
        val body = buildMap {
            put("code", code)
            put("redirect_uri", redirectUri)
            if (!codeVerifier.isNullOrEmpty()) {
                put("code_verifier", codeVerifier)
            }
        }
        val result = workerApi.exchangeCode(body)
        tokenStore.saveTokens(result.accessToken, result.refreshToken, result.expiresIn)
    }

    suspend fun refreshAccessToken(): Boolean {
        val refreshToken = tokenStore.refreshToken
        if (refreshToken.isNullOrEmpty()) return false

        return try {
            val result = workerApi.refreshAccessToken(mapOf("refresh_token" to refreshToken))
            tokenStore.saveTokens(result.accessToken, result.refreshToken, result.expiresIn)
            true
        } catch (e: HttpException) {
            if (e.code() == 429 || e.code() >= 500) throw e
            Log.d(TAG, "refreshAccessToken definitif: ${e.code()}")
            false
        } catch (e: IOException) {
            Log.d(TAG, "refreshAccessToken transien: $e")
            throw e
        }
    }

    suspend fun setUserIdentifier(identifier: String) {
        tokenStore.userIdentifier = identifier
    }

    suspend fun isAuthenticated(): Boolean = tokenStore.accessToken != null

    private fun cacheUser(user: UserDto) {
        tokenStore.cachedUserJson = runCatching { cacheJson.encodeToString(UserDto.serializer(), user) }.getOrNull()
    }

    suspend fun getCurrentUser(): UserDto {
        if (tokenStore.refreshToken != null) {
            val user = osuApi.getMe()
            tokenStore.savedUserId = user.id.toString()
            cacheUser(user)
            return user
        }

        var numericId = tokenStore.savedUserId?.toIntOrNull()
        var username: String? = null

        if (numericId == null) {
            val identifier = tokenStore.userIdentifier
            val parsed = identifier?.toIntOrNull()
            if (parsed != null) {
                numericId = parsed
            } else {
                username = identifier
            }
        }

        val user = when {
            numericId != null -> osuApi.getUser(numericId)
            username != null -> osuApi.getUserByUsername(username)
            else -> throw IllegalStateException(
                "Token client credentials tanpa identifier tersimpan",
            )
        }

        tokenStore.savedUserId = user.id.toString()
        cacheUser(user)
        return user
    }

    suspend fun getUserByMode(userId: Int, mode: String): UserDto {
        return osuApi.getUserByMode(userId, mode)
    }

    suspend fun fetchConfig(): String? {
        return try {
            val config = workerApi.getConfig()
            config.client_id.takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.d(TAG, "fetchConfig failed: $e")
            null
        }
    }

    suspend fun logout() {
        tokenStore.clear()
    }
}
