/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import net.aokaze.osulink.core.navigation.OsuLinkNavHost
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.theme.OsuLinkTheme
import net.aokaze.osulink.core.util.AppLanguage
import net.aokaze.osulink.core.util.forCurrentLanguage
import net.aokaze.osulink.core.util.forLanguage
import net.aokaze.osulink.di.AppContainer
import net.aokaze.osulink.feature.auth.AuthResult
import net.aokaze.osulink.feature.auth.AuthViewModel
import net.aokaze.osulink.ui.components.AffiliationNoticeDialog
import net.aokaze.osulink.ui.components.banner.BannerHost
import net.aokaze.osulink.ui.components.banner.BannerStyle
import net.aokaze.osulink.ui.components.banner.LocalBannerQueue
import net.aokaze.osulink.ui.components.banner.rememberBannerQueue
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService

class MainActivity : ComponentActivity() {

    private var pendingPage by mutableStateOf<Int?>(null)
    private var pendingBeatmapsetId by mutableStateOf<Int?>(null)

    private val container: AppContainer
        get() = (application as OsuLinkApp).container

    private var authService: AuthorizationService? = null

    private fun authorizationService(): AuthorizationService =
        authService ?: AuthorizationService(this).also { authService = it }

    private val authLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val response = result.data?.let { AuthorizationResponse.fromIntent(it) }
        val error = result.data?.let { AuthorizationException.fromIntent(it) }
        container.deliverAuthResult(
            AuthResult(
                code = response?.authorizationCode,
                error = error,
            ),
        )
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.forCurrentLanguage())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readWidgetIntent(intent)
        enableEdgeToEdge()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                container.oauthRequests.collect { request ->
                    runCatching {
                        authLauncher.launch(authorizationService().getAuthorizationRequestIntent(request))
                    }.onFailure {
                        container.deliverAuthResult(AuthResult(code = null, error = null))
                    }
                }
            }
        }

        setContent {

            val context = LocalContext.current
            val languageTag by AppLanguage.tag.collectAsState()
            val localizedContext = remember(languageTag) { context.forLanguage(languageTag) }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
            ) {
                OsuLinkTheme {

                    val focusManager = LocalFocusManager.current
                    val authViewModel: AuthViewModel = viewModel()
                    val authState by authViewModel.state.collectAsState()
                    val banner = rememberBannerQueue()

                    CompositionLocalProvider(LocalBannerQueue provides banner) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = { focusManager.clearFocus() })
                            },
                    ) {
                        OsuLinkNavHost(
                            initialPage = pendingPage ?: 0,
                            requestedPage = pendingPage,
                            openBeatmapsetId = pendingBeatmapsetId,
                            onPageHandled = { pendingPage = null },
                            onBeatmapHandled = { pendingBeatmapsetId = null },
                            viewModel = authViewModel,
                        )

                        AffiliationNoticeDialog()

                        val bannerMessage = authState.backOnlineMessage ?: authState.errorMessage
                            ?: authState.goodbyeMessage ?: authState.helloMessage
                        val bannerColorScheme = MaterialTheme.colorScheme
                        val bannerStyle = when {
                            authState.backOnlineMessage != null -> BannerStyle(
                                containerColor = OsuColors.green,
                                contentColor = Color.White,
                                icon = Icons.Filled.CheckCircle,
                            )
                            authState.errorMessage != null -> BannerStyle(
                                containerColor = bannerColorScheme.errorContainer,
                                contentColor = bannerColorScheme.onErrorContainer,
                                icon = Icons.Filled.Warning,
                            )
                            else -> BannerStyle(
                                containerColor = bannerColorScheme.secondaryContainer,
                                contentColor = bannerColorScheme.onSecondaryContainer,
                                icon = Icons.Filled.Info,
                            )
                        }
                        LaunchedEffect(bannerMessage) {
                            val message = bannerMessage ?: return@LaunchedEffect
                            banner.show(message, bannerStyle)
                            authViewModel.clearBanner()
                        }
                        BannerHost(
                            state = banner,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        authService?.dispose()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readWidgetIntent(intent)
    }

    private fun readWidgetIntent(intent: Intent?) {
        intent?.getIntExtra("osu_open_page", -1)
            ?.takeIf { it in 0..3 }
            ?.let { pendingPage = it }
        intent?.getIntExtra("osu_open_beatmap", -1)
            ?.takeIf { it > 0 }
            ?.let { pendingBeatmapsetId = it }
    }
}

@Composable
fun rememberClickGuard(windowMs: Long = 400L): () -> Boolean {
    var lastTap by remember { mutableLongStateOf(0L) }
    return {
        val now = SystemClock.uptimeMillis()
        if (now - lastTap < windowMs) {
            false
        } else {
            lastTap = now
            true
        }
    }
}
