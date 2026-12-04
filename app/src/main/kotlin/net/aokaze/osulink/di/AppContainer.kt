/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.di

import android.content.Context
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.Json
import net.aokaze.osulink.BuildConfig
import net.aokaze.osulink.core.config.Env
import net.aokaze.osulink.data.bridge.BridgeRepository
import net.aokaze.osulink.data.bridge.LinkClient
import net.aokaze.osulink.data.local.TokenStore
import net.aokaze.osulink.data.remote.AuthInterceptor
import net.aokaze.osulink.data.remote.DatadogApi
import net.aokaze.osulink.data.remote.OsuApi
import net.aokaze.osulink.data.remote.WorkerApi
import net.aokaze.osulink.data.repository.AuthRepository
import net.aokaze.osulink.data.repository.BanchoStatusRepository
import net.aokaze.osulink.data.repository.ContentRepository
import net.aokaze.osulink.data.repository.SkinRepository
import net.aokaze.osulink.feature.auth.AuthResult
import net.openid.appauth.AuthorizationRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val jsonConverter = json.asConverterFactory("application/json".toMediaType())
    val tokenStore = TokenStore(context)
    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()
    private val _oauthRequests = MutableSharedFlow<AuthorizationRequest>(extraBufferCapacity = 1)
    val oauthRequests: SharedFlow<AuthorizationRequest> = _oauthRequests.asSharedFlow()

    fun launchOAuth(request: AuthorizationRequest) {
        _oauthRequests.tryEmit(request)
    }

    private val _authResults = MutableSharedFlow<AuthResult>(extraBufferCapacity = 1)
    val authResults: SharedFlow<AuthResult> = _authResults.asSharedFlow()

    fun deliverAuthResult(result: AuthResult) {
        _authResults.tryEmit(result)
    }

    private val httpLogging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val workerClient = OkHttpClient.Builder()
        .connectTimeout(Env.WORKER_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Env.WORKER_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(httpLogging)
        .build()

    val workerApi: WorkerApi = Retrofit.Builder()
        .baseUrl(Env.WORKER_API_BASE_URL.ensureTrailingSlash())
        .client(workerClient)
        .addConverterFactory(jsonConverter)
        .build()
        .create(WorkerApi::class.java)

    private val authInterceptor = AuthInterceptor(tokenStore, workerApi) {
        _sessionExpired.tryEmit(Unit)
    }

    private val osuClient = OkHttpClient.Builder()
        .connectTimeout(Env.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Env.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(httpLogging)
        .build()

    val osuApi: OsuApi = Retrofit.Builder()
        .baseUrl(Env.API_BASE_URL.ensureTrailingSlash())
        .client(osuClient)
        .addConverterFactory(jsonConverter)
        .build()
        .create(OsuApi::class.java)

    private val datadogClient = OkHttpClient.Builder()
        .connectTimeout(Env.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Env.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val datadogApi: DatadogApi = Retrofit.Builder()
        .baseUrl("https://p.datadoghq.com/")
        .client(datadogClient)
        .addConverterFactory(jsonConverter)
        .build()
        .create(DatadogApi::class.java)

    val authRepository = AuthRepository(tokenStore, workerApi, osuApi)
    val contentRepository = ContentRepository(osuApi)
    val banchoStatusRepository = BanchoStatusRepository(datadogApi)
    val skinRepository = SkinRepository(datadogClient, json)
    val linkClient = LinkClient(context.applicationContext)
    val bridgeRepository = BridgeRepository(
        context.applicationContext,
        tokenStore,
        linkClient.deviceId,
    )
}

private fun String.ensureTrailingSlash(): String =
    if (endsWith("/")) this else "$this/"
