/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.rankings.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.PublicOff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import net.aokaze.osulink.R
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.feature.rankings.RankingsViewModel
import net.aokaze.osulink.ui.components.EmptyState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.OsuPullToRefresh
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.ScrollableFill
import net.aokaze.osulink.ui.components.SearchField
import net.aokaze.osulink.ui.components.SearchToggleButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingsScreen(
    onOpenProfile: (Int) -> Unit,
    viewModel: RankingsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    var searchBarBounds by remember { mutableStateOf<Rect?>(null) }
    var columnOrigin by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(listState, state.rows.size, state.searchQuery) {
        if (state.searchQuery.isNotEmpty()) return@LaunchedEffect
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (lastVisible >= state.rows.size - 1) viewModel.onScrollNearEnd()
            }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_rankings,
                            title = stringResource(R.string.nav_rankings),
                        )
                    },
                    actions = {
                                                SearchToggleButton(
                            isOpen = state.isSearchOpen,
                            onToggle = { viewModel.toggleSearch() },
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onGloballyPositioned { columnOrigin = it.positionInRoot() }
                .pointerInput(searchBarBounds) {
                    awaitPointerEventScope {
                        var down: Offset? = null
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val c = event.changes.firstOrNull() ?: continue
                            if (c.pressed) {
                                if (down == null) down = c.position
                            } else if (!c.pressed && down != null) {
                                val from = down!!
                                down = null
                                val moved = (c.position - from).getDistance() > 24f
                                val onField = searchBarBounds?.contains(from + columnOrigin) == true
                                if (!moved && !onField) {
                                    focusManager.clearFocus()
                                }
                            }
                        }
                    }
                }
        ) {

            CountryFilter(
                selected = viewModel.selectedCountryCode,
                onSelect = { viewModel.selectCountry(it) },
                onClear = { viewModel.selectCountry(null) },
            )

            AnimatedVisibility(
                visible = state.isSearchOpen,
                modifier = Modifier.padding(horizontal = 12.dp),
            ) {
                SearchField(
                    query = state.searchQuery,
                    placeholder = stringResource(R.string.rankings_search_hint),
                    onQueryChange = { viewModel.onQueryChanged(it) },
                    onSearch = { viewModel.onSearchSubmit() },
                    onClear = { viewModel.clearSearchQuery() },
                    onBoundsChanged = { searchBarBounds = it },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            HeaderDivider()

            OsuPullToRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isLoading && state.rows.isEmpty() -> ScrollableFill {
                        OsuSpinner(size = 48.dp)
                    }
                    state.error != null && state.rows.isEmpty() -> {
                        ErrorState(
                            message = state.error!!,
                            isLoading = state.isRefreshing || state.isLoading,

                            onRetry = { RootRefresh.request() },
                        )
                    }
                    state.displayRows.isEmpty() && !state.isLoading -> ScrollableFill {
                        EmptyState(
                            icon = when {
                                state.searchQuery.isNotEmpty() -> Icons.Rounded.SearchOff

                                viewModel.selectedCountryCode != null -> Icons.Rounded.PublicOff
                                else -> Icons.Rounded.Leaderboard
                            },
                            text = when {
                                state.searchQuery.isNotEmpty() ->
                                    stringResource(R.string.rankings_no_matching) + " \"${state.searchQuery}\""
                                viewModel.selectedCountryCode != null ->
                                    stringResource(R.string.rankings_no_players_country)
                                else ->
                                    stringResource(R.string.rankings_no_data)
                            },
                        )
                    }
                    else -> {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(
                                items = state.displayRows,
                                key = { _, row -> row.user.id },
                            ) { index, row ->

                                if (index > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                                UserTile(
                                    row = row,
                                    onOpen = { row.user.id.let(onOpenProfile) },
                                )
                            }

                            val showBottomLoader = state.isSearchingApi ||
                                (state.searchQuery.isEmpty() &&
                                    (state.isLoadingMore || (state.hasMore && !state.isLoading)))
                            if (showBottomLoader) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        OsuSpinner(size = 32.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
