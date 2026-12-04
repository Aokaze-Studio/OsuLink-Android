/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.home.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.auth.AuthViewModel
import net.aokaze.osulink.feature.maps.ui.MapsScreen
import net.aokaze.osulink.feature.rankings.ui.RankingsScreen
import net.aokaze.osulink.feature.search.SearchViewModel
import net.aokaze.osulink.feature.search.ui.SearchMorphOverlay
import net.aokaze.osulink.feature.search.ui.SearchScreen
import net.aokaze.osulink.feature.settings.ui.SettingsScreen
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.anim.LocalScreenVisible
import net.aokaze.osulink.ui.components.navigation.AnimatedBottomNav
import net.aokaze.osulink.ui.components.navigation.BottomNavItem

private const val SETTLE_DELAY_MS = 120L

@Composable
fun MainShell(
    initialPage: Int = 0,
    requestedPage: Int? = null,
    onRequestedPageHandled: () -> Unit = {},
    viewModel: AuthViewModel,
    searchViewModel: SearchViewModel,
    onOpenProfile: (Int) -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
    onOpenSkinDetail: (SkinDto) -> Unit,
    onOpenRailDetail: (String) -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenContributors: () -> Unit,
    onOpenDataSources: () -> Unit = {},
    onOpenBanchoStatus: () -> Unit = {},
    onOpenSavedMaps: () -> Unit,
    onOpenLanguagePicker: () -> Unit = {},
    onOpenPairing: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var currentPage by rememberSaveable { mutableStateOf(initialPage.coerceIn(0, 3)) }

    LaunchedEffect(requestedPage) {
        val page = requestedPage ?: return@LaunchedEffect
        currentPage = page.coerceIn(0, 3)
        onRequestedPageHandled()
    }

    val guard = rememberClickGuard()
    val context = LocalContext.current

    val items = listOf(
        BottomNavItem(
            iconRes = R.drawable.ic_osu_nav_home,
            selectedIconRes = R.drawable.ic_osu_nav_home,
            label = stringResource(R.string.nav_dashboard),
        ),
        BottomNavItem(
            iconRes = R.drawable.ic_osu_nav_beatmapsets,
            selectedIconRes = R.drawable.ic_osu_nav_beatmapsets,
            label = stringResource(R.string.nav_maps),
        ),
        BottomNavItem(
            iconRes = R.drawable.ic_osu_nav_rankings,
            selectedIconRes = R.drawable.ic_osu_nav_rankings,
            label = stringResource(R.string.nav_rankings),
        ),
        BottomNavItem(
            iconRes = R.drawable.ic_osu_nav_settings,
            selectedIconRes = R.drawable.ic_osu_nav_settings,
            label = stringResource(R.string.nav_settings),
        ),
    )

    val user = state.user

    var searchMounted by rememberSaveable { mutableStateOf(false) }
    var fabCenter by remember { mutableStateOf(Offset.Zero) }

    val searchMorph = remember { Animatable(if (searchMounted) 1f else 0f) }
    val morphScope = rememberCoroutineScope()

    var searchSettled by rememberSaveable { mutableStateOf(searchMounted) }

    fun openSearch() {
        if (searchMounted) return
        searchMounted = true
        searchSettled = false
        morphScope.launch {
            searchMorph.snapTo(0f)
            searchMorph.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing),
            )

            delay(SETTLE_DELAY_MS)
            searchSettled = true
        }
    }

    fun closeSearch() {
        if (!searchMounted) return
        searchSettled = false
        morphScope.launch {
            searchMorph.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            )
            searchMounted = false
        }
    }

    BackHandler(enabled = searchMounted) { closeSearch() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {

        Box(Modifier.fillMaxSize()) {
            val pages = listOf<@Composable () -> Unit>(
                {
                    DashboardScreen(
                        viewModel = viewModel,
                        onOpenProfile = onOpenProfile,
                    )
                },
                {
                    MapsScreen(
                        userId = user?.id,
                        onOpenBeatmapDetail = onOpenBeatmapDetail,
                        onOpenSavedMaps = onOpenSavedMaps,
                    )
                },
                { RankingsScreen(onOpenProfile = onOpenProfile) },
                {
                    SettingsScreen(
                        onOpenLicenses = onOpenLicenses,
                        onOpenContributors = onOpenContributors,
                        onOpenDataSources = onOpenDataSources,
                        onOpenBanchoStatus = onOpenBanchoStatus,
                        onOpenLanguagePicker = onOpenLanguagePicker,
                        onOpenPairing = onOpenPairing,
                    )
                },
            )

            val pageStateHolder = rememberSaveableStateHolder()
            val activePage = currentPage.coerceIn(0, 3)

            AnimatedContent(
                targetState = activePage,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                label = "mainPage",
            ) { page ->
                pageStateHolder.SaveableStateProvider(page) {
                    CompositionLocalProvider(
                        LocalScreenVisible provides (page == activePage),
                    ) {
                        pages[page]()
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(88.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.2f to Color.Black.copy(alpha = 0.35f),
                            0.7f to Color.Black.copy(alpha = 0.75f),
                            1f to Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )

        AnimatedBottomNav(
            currentIndex = currentPage,
            onTap = { index ->
                if (!guard()) return@AnimatedBottomNav
                Haptic.perform(context, Haptic.Selection)
                currentPage = index
            },
            items = items,
            modifier = Modifier.align(Alignment.BottomCenter),

            fabAlpha = if (searchMounted) 0f else 1f,
            onSearchClick = { openSearch() },
            onSearchFabCenter = { fabCenter = it },
        )

        if (searchMounted) {
            SearchMorphOverlay(
                morph = searchMorph,
                fabCenter = fabCenter,
                modifier = Modifier.fillMaxSize().zIndex(20f),
            ) {
                SearchScreen(
                    onClose = { closeSearch() },
                    onOpenBeatmapDetail = onOpenBeatmapDetail,
                    onOpenSkinDetail = onOpenSkinDetail,
                    onOpenRailDetail = onOpenRailDetail,
                    ready = searchSettled,
                    viewModel = searchViewModel,
                )
            }
        }
    }
}
