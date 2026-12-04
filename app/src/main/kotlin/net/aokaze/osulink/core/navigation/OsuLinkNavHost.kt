/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import net.aokaze.UpdateFeatures.UpdateCheckViewModel
import net.aokaze.UpdateFeatures.UpdatePopup
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.feature.auth.AuthStatus
import net.aokaze.osulink.feature.auth.AuthViewModel
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.auth.ui.LoginScreen
import net.aokaze.osulink.feature.beatmap.ui.BeatmapDetailScreen
import net.aokaze.osulink.feature.search.DiscoverRail
import net.aokaze.osulink.feature.search.SearchViewModel
import net.aokaze.osulink.feature.search.ui.DiscoverRailScreen
import net.aokaze.osulink.feature.search.ui.SkinDetailScreen
import net.aokaze.osulink.feature.home.ui.MainShell
import net.aokaze.osulink.feature.pairing.ui.PairingScreen
import net.aokaze.osulink.feature.profile.ui.ProfileScreen
import net.aokaze.osulink.feature.savedmaps.ui.SavedMapsScreen
import net.aokaze.osulink.feature.settings.ui.ContributorsScreen
import net.aokaze.osulink.feature.settings.ui.DataSourcesScreen
import net.aokaze.osulink.feature.settings.ui.LanguagePickerScreen
import net.aokaze.osulink.feature.settings.ui.LicensesScreen
import net.aokaze.osulink.feature.settings.ui.bancho.BanchoStatusScreen
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.banner.BannerStyle
import net.aokaze.osulink.ui.components.banner.LocalBannerQueue

private const val NavDuration = 280

@Composable
fun OsuLinkNavHost(
    viewModel: AuthViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel(),
    updateViewModel: UpdateCheckViewModel = viewModel(),
    initialPage: Int = 0,
    requestedPage: Int? = null,
    openBeatmapsetId: Int? = null,
    onPageHandled: () -> Unit = {},
    onBeatmapHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val updateInfo by updateViewModel.updateInfo.collectAsStateWithLifecycle()
    val guard = rememberClickGuard()

    val context = LocalContext.current
    val banner = LocalBannerQueue.current
    val bridgeRepository = remember(context) {
        (context.applicationContext as OsuLinkApp).container.bridgeRepository
    }
    val pairing by bridgeRepository.pairing.collectAsStateWithLifecycle()
    val online by bridgeRepository.online.collectAsStateWithLifecycle()
    var bridgeConnected by remember { mutableStateOf<Boolean?>(null) }

    val bridgeColorScheme = MaterialTheme.colorScheme
    val connectedBannerStyle = BannerStyle(
        containerColor = bridgeColorScheme.primary,
        contentColor = bridgeColorScheme.onPrimary,
        icon = Icons.Filled.CheckCircle,
    )
    val disconnectedBannerStyle = BannerStyle(
        containerColor = bridgeColorScheme.errorContainer,
        contentColor = bridgeColorScheme.onErrorContainer,
        icon = Icons.Filled.Warning,
    )

    LaunchedEffect(pairing?.key, online) {
        val connected = pairing != null && online == true
        val previous = bridgeConnected
        bridgeConnected = connected
        if (previous == null || previous == connected) return@LaunchedEffect

        banner?.show(
            context.getString(
                if (connected) R.string.bridge_connected else R.string.bridge_disconnected,
            ),
            if (connected) connectedBannerStyle else disconnectedBannerStyle,
        )
    }

    LaunchedEffect(Unit) {
        updateViewModel.checkForUpdate()
        viewModel.checkAuthStatus()
        delay(10_000)
        viewModel.setTimeoutError()
    }

    LaunchedEffect(state.status) {
        val current = navController.currentDestination?.route
        val navigateTo: String? = when (state.status) {
            AuthStatus.AUTHENTICATED -> AppRoutes.HOME
            AuthStatus.UNAUTHENTICATED -> AppRoutes.LOGIN
            AuthStatus.ERROR -> if (state.user != null) AppRoutes.HOME else AppRoutes.LOGIN
            else -> null
        }

        if (navigateTo != null && current != navigateTo) {
            navController.navigate(navigateTo) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }

    }

    LaunchedEffect(requestedPage, state.status) {
        if (requestedPage == null) return@LaunchedEffect
        if (state.status != AuthStatus.AUTHENTICATED) return@LaunchedEffect
        if (navController.currentDestination?.route != AppRoutes.HOME) {
            navController.navigate(AppRoutes.HOME) {
                popUpTo(AppRoutes.HOME)
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(openBeatmapsetId, state.status) {
        val beatmapsetId = openBeatmapsetId ?: return@LaunchedEffect
        if (state.status != AuthStatus.AUTHENTICATED) return@LaunchedEffect
        navController.navigate(AppRoutes.beatmapDetail(beatmapsetId)) { launchSingleTop = true }
        onBeatmapHandled()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
    NavHost(
        navController = navController,

        startDestination = AppRoutes.SPLASH,
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(NavDuration),
                initialOffsetX = { it },
            )
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(NavDuration),
                targetOffsetX = { -it / 3 },
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(NavDuration),
                initialOffsetX = { -it / 3 },
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(NavDuration),
                targetOffsetX = { it },
            )
        },
    ){
        composable(AppRoutes.SPLASH) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                OsuSpinner(size = 40.dp)
            }
        }
        composable(AppRoutes.LOGIN) { LoginScreen(viewModel) }
        composable(AppRoutes.HOME) {
            MainShell(
                initialPage = initialPage,
                requestedPage = requestedPage,
                onRequestedPageHandled = onPageHandled,
                viewModel = viewModel,
                searchViewModel = searchViewModel,
                onOpenProfile = { userId ->
                    if (guard()) navController.navigate(AppRoutes.profile(userId))
                },
                onOpenBeatmapDetail = { beatmapsetId ->
                    if (guard()) navController.navigate(AppRoutes.beatmapDetail(beatmapsetId))
                },
                onOpenSkinDetail = { skin ->
                    if (guard()) navController.navigate(AppRoutes.skinDetail(skin.slug))
                },
                onOpenRailDetail = { rail ->
                    if (guard()) navController.navigate(AppRoutes.railDetail(rail))
                },
                onOpenLicenses = {
                    if (guard()) navController.navigate(AppRoutes.LICENSES)
                },
                onOpenContributors = {
                    if (guard()) navController.navigate(AppRoutes.CONTRIBUTORS)
                },
                onOpenDataSources = {
                    if (guard()) navController.navigate(AppRoutes.DATA_SOURCES)
                },
                onOpenBanchoStatus = {
                    if (guard()) navController.navigate(AppRoutes.BANCHO_STATUS)
                },
                onOpenSavedMaps = {
                    if (guard()) navController.navigate(AppRoutes.SAVED_MAPS)
                },
                onOpenLanguagePicker = {
                    if (guard()) navController.navigate(AppRoutes.LANGUAGE_PICKER)
                },
                onOpenPairing = {
                    if (guard()) navController.navigate(AppRoutes.PAIRING)
                },
            )
        }
        composable(AppRoutes.PAIRING) {
            PairingScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable(AppRoutes.LANGUAGE_PICKER) {
            LanguagePickerScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable(AppRoutes.SAVED_MAPS) {
            SavedMapsScreen(
                onBack = { navController.popBackStack() },
                onOpenBeatmapDetail = { beatmapsetId ->
                    if (guard()) navController.navigate(AppRoutes.beatmapDetail(beatmapsetId))
                },
            )
        }
        composable(AppRoutes.railPattern()) { entry ->
            val railName = entry.arguments?.getString(AppRoutes.RAIL_ARG).orEmpty()
            val rail = DiscoverRail.entries.firstOrNull { it.name == railName }
            if (rail != null) {
                DiscoverRailScreen(
                    rail = rail,
                    onBack = { navController.popBackStack() },
                    onOpenBeatmapDetail = { beatmapsetId ->
                        if (guard()) navController.navigate(AppRoutes.beatmapDetail(beatmapsetId))
                    },
                    viewModel = searchViewModel,
                )
            }
        }
        composable(AppRoutes.skinPattern()) { entry ->
            val slug = entry.arguments?.getString(AppRoutes.SKIN_ARG).orEmpty()
            val searchState by searchViewModel.state.collectAsStateWithLifecycle()
            val skin = remember(slug, searchState.skins) {
                searchState.skins.firstOrNull { it.slug == slug } ?: SkinDto(slug = slug)
            }
            SkinDetailScreen(
                skin = skin,
                onBack = { navController.popBackStack() },
                onOpenPairing = {
                    if (guard()) navController.navigate(AppRoutes.PAIRING)
                },
            )
        }
        composable(AppRoutes.LICENSES) {
            LicensesScreen(onBack = { navController.popBackStack() })
        }
        composable(AppRoutes.CONTRIBUTORS) {
            ContributorsScreen(onBack = { navController.popBackStack() })
        }
        composable(AppRoutes.DATA_SOURCES) {
            DataSourcesScreen(onBack = { navController.popBackStack() })
        }
        composable(AppRoutes.BANCHO_STATUS) {
            BanchoStatusScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.profilePattern(),
            arguments = listOf(navArgument(AppRoutes.PROFILE_ARG) { type = NavType.IntType }),
        ) { entry ->
            val userId = entry.arguments?.getInt(AppRoutes.PROFILE_ARG) ?: return@composable
            ProfileScreen(
                userId = userId,
                onBack = { navController.popBackStack() },
                onOpenBeatmapDetail = { beatmapsetId ->
                    if (guard()) navController.navigate(AppRoutes.beatmapDetail(beatmapsetId))
                },
            )
        }
        composable(
            route = AppRoutes.beatmapPattern(),
            arguments = listOf(navArgument(AppRoutes.BEATMAP_ARG) { type = NavType.IntType }),
        ) { entry ->
            val beatmapsetId = entry.arguments?.getInt(AppRoutes.BEATMAP_ARG) ?: return@composable
            BeatmapDetailScreen(
                beatmapsetId = beatmapsetId,
                currentUserId = state.user?.id,
                onBack = { navController.popBackStack() },
                onOpenProfile = { userId ->
                    if (guard()) navController.navigate(AppRoutes.profile(userId))
                },
                onOpenPairing = {
                    if (guard()) navController.navigate(AppRoutes.PAIRING)
                },
            )
        }
    }

    updateInfo?.let { info ->
        UpdatePopup(
            versionName = info.remoteVerName,
            onUpdate = { updateViewModel.openUpdatePage() },
            onDismiss = { updateViewModel.dismiss() },
        )
    }

    }
}
