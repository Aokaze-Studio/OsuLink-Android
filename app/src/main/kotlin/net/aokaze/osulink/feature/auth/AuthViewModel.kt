/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.auth

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.security.SecureRandom
import java.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.config.Env
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.core.util.forCurrentLanguage
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.local.WidgetDataStore
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.data.remote.classifyError
import net.aokaze.osulink.widget.WidgetMode
import net.aokaze.osulink.widget.WidgetRefreshWorker
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import retrofit2.HttpException

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.authRepository
    private val contentRepository = container.contentRepository
    private val appContext = getApplication<Application>()
    private var wasOffline: Boolean = false
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            if (wasOffline) {
                wasOffline = false
                val msg = appContext.forCurrentLanguage().getString(R.string.banner_back_online)
                _state.value = _state.value.copy(
                    errorMessage = null,
                    backOnlineMessage = msg,
                )
            }
        }

        override fun onLost(network: Network) {
            wasOffline = true
            val msg = appContext.forCurrentLanguage().getString(R.string.error_no_internet)
            _state.value = _state.value.copy(
                errorMessage = msg,
                backOnlineMessage = null,
            )
        }
    }

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private var authCheckInProgress = false
    private var loginInProgress = false

    init {
        wasOffline = !isOnline(appContext)
        viewModelScope.launch {
            container.sessionExpired.collect {
                logout()
            }
        }

        viewModelScope.launch {
            RootRefresh.requests.collect {
                if (_state.value.user != null) refreshUser() else checkAuthStatus()
            }
        }

        viewModelScope.launch {
            container.authResults.collect { result ->
                handleAuthResult(result)
            }
        }

        viewModelScope.launch {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@launch
            cm.registerDefaultNetworkCallback(networkCallback, Handler(Looper.getMainLooper()))
        }
    }

    private fun handleAuthResult(result: AuthResult) {
        val code = result.code
        if (code != null && code.isNotEmpty()) {
            loginInProgress = true
            viewModelScope.launch { continueLoginWithCode(code) }
            return
        }

        loginInProgress = false

        val error = result.error
        val wasAuthenticating = _state.value.status == AuthStatus.AUTHENTICATING
        val isCancel = (error is AuthorizationException &&
            error.error == AuthorizationException.GeneralErrors.USER_CANCELED_AUTH_FLOW.error) ||
            (error == null && result.code == null)

        if (isCancel) {
            if (wasAuthenticating) {
                _state.value = AuthState(status = AuthStatus.UNAUTHENTICATED)
            }
            return
        }

        if (wasAuthenticating) {
            _state.value = AuthState(
                status = AuthStatus.ERROR,
                errorMessage = appContext.forCurrentLanguage().getString(R.string.error_login_generic),
            )
        }
    }

    fun loginWithOsu() {
        if (loginInProgress) return
        loginInProgress = true
        _state.value = _state.value.copy(status = AuthStatus.AUTHENTICATING, errorMessage = null)
        viewModelScope.launch {
            val clientId = repository.fetchConfig()
            if (clientId.isNullOrBlank()) {
                loginInProgress = false
                _state.value = _state.value.copy(
                    status = AuthStatus.ERROR,
                    errorMessage = appContext.forCurrentLanguage().getString(R.string.error_worker),
                )
                return@launch
            }
            startOAuthFlow(clientId)
        }
    }

    private fun startOAuthFlow(clientId: String) {
        val serviceConfig = AuthorizationServiceConfiguration(
            Uri.parse(Env.AUTHORIZE_ENDPOINT),
            Uri.parse(Env.TOKEN_ENDPOINT),
        )

        val codeVerifier = generateCodeVerifier()
        container.tokenStore.pendingCodeVerifier = codeVerifier

        val request = AuthorizationRequest.Builder(
            serviceConfig,
            clientId,
            ResponseTypeValues.CODE,
            Uri.parse(Env.REDIRECT_URI),
        )
            .setScopes(Env.SCOPES.toSet())
            .setCodeVerifier(codeVerifier)
            .build()

        container.launchOAuth(request)
    }

    private suspend fun continueLoginWithCode(code: String) {
        try {
            val codeVerifier = container.tokenStore.pendingCodeVerifier
            repository.loginWithCode(
                code = code,
                redirectUri = Env.REDIRECT_URI,
                codeVerifier = codeVerifier,
            )
            onAuthenticated(repository.getCurrentUser(), showHello = true)
        } catch (e: Throwable) {
            Log.d(TAG, "Login via osu! error: $e")
            handleLoginError(e)
        } finally {
            container.tokenStore.pendingCodeVerifier = null
            loginInProgress = false
        }
    }

    private suspend fun handleLoginError(error: Throwable) {
        if (repository.isAuthenticated()) {
            checkAuthStatus()
        } else if (_state.value.status != AuthStatus.UNAUTHENTICATED) {
            _state.value = AuthState(
                status = AuthStatus.ERROR,
                errorMessage = loginErrorMessage(error),
            )
        }
    }

    private fun loginErrorMessage(e: Throwable): String {
        if (e is HttpException && e.code() == 429) {
            return appContext.forCurrentLanguage().getString(R.string.error_login_too_many)
        }
        return classifyError(appContext, e).message
    }

    fun loginWithIdentifier(identifier: String) {
        if (loginInProgress) return
        loginInProgress = true
        viewModelScope.launch {
            _state.value = _state.value.copy(status = AuthStatus.AUTHENTICATING, errorMessage = null)
            try {
                repository.loginWithCredentials(identifier)
                repository.setUserIdentifier(identifier)
                onAuthenticated(repository.getCurrentUser(), showHello = true)
            } catch (e: Throwable) {
                _state.value = AuthState(
                    status = AuthStatus.ERROR,
                    errorMessage = loginErrorMessage(e),
                )
            } finally {
                loginInProgress = false
            }
        }
    }

    fun checkAuthStatus() {
        if (authCheckInProgress) return
        authCheckInProgress = true
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(status = AuthStatus.AUTHENTICATING, errorMessage = null)

                if (!repository.isAuthenticated()) {
                    val offlineMsg = if (!isOnline(appContext)) {
                        appContext.forCurrentLanguage().getString(R.string.error_no_internet)
                    } else {
                        null
                    }
                    _state.value = AuthState(
                        status = AuthStatus.UNAUTHENTICATED,
                        errorMessage = offlineMsg,
                    )
                    return@launch
                }
                onAuthenticated(repository.getCurrentUser(), fetchSkills = true)
            } catch (e: Throwable) {
                handleCheckAuthError(e)
            } finally {
                authCheckInProgress = false
            }
        }
    }

    private suspend fun handleCheckAuthError(e: Throwable) {
        Log.d(TAG, "Check auth error: $e")
        if (repository.isAuthenticated()) {
            val cached = repository.cachedUser
            cached?.let { WidgetDataStore.updateWithUser(appContext, it) }
            _state.value = AuthState(
                status = AuthStatus.AUTHENTICATED,
                user = cached ?: _state.value.user,
                errorMessage = classifyError(appContext, e).message,
            )
            return
        }
        _state.value = AuthState(status = AuthStatus.UNAUTHENTICATED)
    }

    fun setTimeoutError() {
        val current = _state.value
        if (current.status != AuthStatus.INITIAL && current.status != AuthStatus.AUTHENTICATING) {
            return
        }
        viewModelScope.launch {
            if (repository.isAuthenticated()) {
                _state.value = AuthState(
                    status = AuthStatus.AUTHENTICATED,
                    user = current.user ?: repository.cachedUser,
                    errorMessage = appContext.forCurrentLanguage().getString(R.string.error_no_internet),
                )

            } else {
                _state.value = AuthState(
                    status = AuthStatus.ERROR,
                    errorMessage = appContext.forCurrentLanguage().getString(R.string.error_no_internet),
                )
            }
        }
    }

    suspend fun refreshUser(): String? {
        return try {
            onAuthenticated(repository.getCurrentUser(), fetchSkills = true, forceSkills = true)
            null
        } catch (e: Throwable) {
            classifyError(appContext, e).message
        }
    }

    private fun onAuthenticated(
        user: UserDto,
        fetchSkills: Boolean = false,
        forceSkills: Boolean = false,
        showHello: Boolean = false,
    ) {
        _state.value = AuthState(
            status = AuthStatus.AUTHENTICATED,
            user = user,
            helloMessage = if (showHello) {
                val playerName = user.username?.takeIf { it.isNotBlank() }
                    ?: appContext.forCurrentLanguage()
                        .getString(R.string.common_osu_player)
                appContext.forCurrentLanguage()
                    .getString(R.string.settings_hello, playerName)
            } else {
                null
            },
        )
        DataCache.set(DataCache.profile(user.id), user)
        WidgetDataStore.updateWithUser(appContext, user)
        syncWidgetsToSelectedMode()
        WidgetRefreshWorker.schedule(appContext)
        syncRecentPlayFromCache()
        if (fetchSkills) {
            fetchSkillsForWidget(force = forceSkills)
        }
    }

    private fun syncRecentPlayFromCache() {
        val user = _state.value.user ?: return
        val cached = runCatching {
            DataCache.get<List<ScoreDto>>(DataCache.recentScores(user.id))
        } .getOrNull()

        if (cached != null) {
            applyRecentPlay(contentRepository.latestPlayedScore(cached))
            return
        }

        viewModelScope.launch {
            runCatching { contentRepository.getLatestPassedScore(user.id) }
            .onSuccess { applyRecentPlay(it) }
        }
    }

    private fun applyRecentPlay(score: ScoreDto?) {
        val state = net.aokaze.osulink.widget.RecentPlayStateStore
        if (score == null) {
            state.set(appContext, state.EMPTY)
            return
        }
        WidgetDataStore.updateWithRecentPlay(appContext, score)
        state.set(appContext, state.DATA)
    }
    private var skillsFetchedForSession = false

    private fun fetchSkillsForWidget(force: Boolean = false) {
        if (!force && skillsFetchedForSession) return
        skillsFetchedForSession = true
        viewModelScope.launch {
            val username = _state.value.user?.username?.takeIf { it.isNotBlank() }
                ?: appContext.getSharedPreferences(
                    WidgetDataStore.PREFS_NAME,
                    android.content.Context.MODE_PRIVATE,
                ).getString(WidgetDataStore.KEY_USERNAME, null)?.takeIf { it.isNotBlank() }
                ?: return@launch
            val data = net.aokaze.osulink.data.skills.SkillsFetcher.fetch(username)
            if (data != null) {
                WidgetDataStore.setSkillsData(appContext, data)
            }
        }
    }

    private fun syncWidgetsToSelectedMode() {
        val mode = WidgetDataStore.getWidgetMode(appContext)
        if (mode == "std") return
        fetchWidgetModeStats(mode, "syncWidgetsToSelectedMode")
    }

    private fun fetchWidgetModeStats(mode: String, tag: String) {
        val base = _state.value.user ?: return
        viewModelScope.launch {
            try {
                val modeUser = repository.getUserByMode(base.id, WidgetMode.apiMode(mode))
                WidgetDataStore.updateWithUser(appContext, base.copy(statistics = modeUser.statistics))
            } catch (e: Throwable) {
                Log.d(TAG, "$tag($mode) gagal: $e")
            }
        }
    }

    fun clearError() {
        if (_state.value.errorMessage != null) {
            _state.value = _state.value.copy(errorMessage = null)
        }
    }

    fun logout() {
        viewModelScope.launch {
            val username = _state.value.user?.username?.takeIf { it.isNotBlank() }
                ?: appContext.forCurrentLanguage()
                    .getString(R.string.common_osu_player)
            repository.logout()
            DataCache.clear()
            WidgetDataStore.clear(appContext)
            WidgetDataStore.clearRecentPlay(appContext)

            _state.value = AuthState(
                status = AuthStatus.UNAUTHENTICATED,
                goodbyeMessage = appContext.forCurrentLanguage().getString(R.string.settings_goodbye, username),
            )
        }
    }

    fun clearGoodbye() {
        if (_state.value.goodbyeMessage != null) {
            _state.value = _state.value.copy(goodbyeMessage = null)
        }
    }

    fun clearHello() {
        if (_state.value.helloMessage != null) {
            _state.value = _state.value.copy(helloMessage = null)
        }
    }

    fun clearBackOnline() {
        if (_state.value.backOnlineMessage != null) {
            _state.value = _state.value.copy(backOnlineMessage = null)
        }
    }

    fun clearBanner() {
        _state.value = _state.value.copy(
            errorMessage = null,
            goodbyeMessage = null,
            helloMessage = null,
            backOnlineMessage = null,
        )
    }

    override fun onCleared() {
        super.onCleared()
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        runCatching { cm?.unregisterNetworkCallback(networkCallback) }
    }

    private fun isOnline(context: Context = appContext): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        private const val TAG = "AuthViewModel"

        private fun generateCodeVerifier(): String {
            val bytes = ByteArray(64)
            SecureRandom().nextBytes(bytes)
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        }
    }
}
