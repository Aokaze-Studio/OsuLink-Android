/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.maps.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aokaze.osulink.R
import net.aokaze.osulink.feature.maps.MapsViewModel
import net.aokaze.osulink.ui.components.OsuTabs
import net.aokaze.osulink.ui.components.ScreenTitle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapsScreen(
    userId: Int?,
    onOpenBeatmapDetail: (Int) -> Unit,
    onOpenSavedMaps: () -> Unit = {},
    viewModel: MapsViewModel = viewModel(),
) {

    val recentListState = rememberLazyListState()
    val bestListState = rememberLazyListState()
    val mostPlayedListState = rememberLazyListState()
    val favouriteListState = rememberLazyListState()

    LaunchedEffect(userId) {
        if (userId != null) viewModel.load(userId)
    }

    val colorScheme = MaterialTheme.colorScheme

    val tabs = listOf(
        stringResource(R.string.maps_last_play),
        stringResource(R.string.maps_best_scores),
        stringResource(R.string.maps_most_played),
        stringResource(R.string.maps_loved),
    )
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_beatmapsets,
                            title = stringResource(R.string.nav_maps),
                        )
                    },
                    actions = {
                        IconButton(onClick = onOpenSavedMaps) {
                            Box {
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    contentDescription = stringResource(R.string.saved_maps_title),
                                    modifier = Modifier.offset(x = (-2).dp, y = 2.dp).size(22.dp),
                                    tint = colorScheme.onSurface.copy(alpha = 0.4f),
                                )
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.offset(x = 2.dp, y = (-2).dp).size(22.dp),
                                    tint = colorScheme.primary,
                                )
                            }
                        }
                    },
                )

            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OsuTabs(
                selectedIndex = pagerState.currentPage,
                onSelect = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
                tabs = tabs,
            )

            if (userId == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.maps_login_needed),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(24.dp),
                    )
                }
                return@Column
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> {
                        val state by viewModel.recent.collectAsStateWithLifecycle()
                        ScoreTabContent(
                            state = state,
                            listState = recentListState,
                            onRefresh = { viewModel.refresh(userId) },
                            onLoadMore = { viewModel.loadMoreRecent(userId) },
                            onOpenBeatmapDetail = onOpenBeatmapDetail,
                        )
                    }
                    1 -> {
                        val state by viewModel.best.collectAsStateWithLifecycle()
                        ScoreTabContent(
                            state = state,
                            listState = bestListState,
                            onRefresh = { viewModel.refresh(userId) },
                            onLoadMore = { viewModel.loadMoreBest(userId) },
                            onOpenBeatmapDetail = onOpenBeatmapDetail,
                            showPp = true,
                        )
                    }
                    2 -> {
                        val state by viewModel.mostPlayed.collectAsStateWithLifecycle()
                        MostPlayedTabContent(
                            state = state,
                            listState = mostPlayedListState,
                            onRefresh = { viewModel.refresh(userId) },
                            onLoadMore = { viewModel.loadMoreMostPlayed(userId) },
                            onOpenBeatmapDetail = onOpenBeatmapDetail,
                        )
                    }
                    else -> {
                        val state by viewModel.favourite.collectAsStateWithLifecycle()
                        FavouriteTabContent(
                            state = state,
                            listState = favouriteListState,
                            onRefresh = { viewModel.refresh(userId) },
                            onLoadMore = { viewModel.loadMoreFavourite(userId) },
                            onOpenBeatmapDetail = onOpenBeatmapDetail,
                        )
                    }
                }
            }
        }
    }
}
