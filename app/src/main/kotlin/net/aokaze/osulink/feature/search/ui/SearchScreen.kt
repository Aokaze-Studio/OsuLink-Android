/* GNU Affero General Public License v3.0
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.difficultyColor
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.feature.beatmap.ui.StatusBadge
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.search.DiscoverRailData
import net.aokaze.osulink.feature.search.SearchTab
import net.aokaze.osulink.feature.search.SearchUiState
import net.aokaze.osulink.feature.search.SearchViewModel
import net.aokaze.osulink.ui.components.EmptyState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.MapCoverImage
import net.aokaze.osulink.ui.components.MapModeCounts
import net.aokaze.osulink.ui.components.OsuPullToRefresh
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.OsuTabs
import net.aokaze.osulink.ui.components.ScrollableFill
import net.aokaze.osulink.ui.components.SearchField
import net.aokaze.osulink.ui.components.SearchToggleButton

@Composable
fun SearchScreen(
    onClose: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
    onOpenSkinDetail: (SkinDto) -> Unit,
    onOpenRailDetail: (String) -> Unit,
    ready: Boolean = true,
    viewModel: SearchViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colorScheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    LaunchedEffect(ready) {
        if (ready) viewModel.loadDiscovery()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { focusManager.clearFocus() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.search_close),
                    tint = colorScheme.onSurface.copy(alpha = 0.8f),
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(R.string.search_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            SearchToggleButton(
                isOpen = state.isSearchOpen,
                onToggle = viewModel::toggleSearch,
            )
        }

        AnimatedVisibility(
            visible = state.isSearchOpen,
            enter = expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(220),
            ) + fadeIn(tween(180)),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(180),
            ) + fadeOut(tween(140)),
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            SearchField(
                query = state.query,
                placeholder = stringResource(
                    if (state.tab == SearchTab.SKINS) {
                        R.string.search_hint_skins
                    } else {
                        R.string.search_hint_beatmaps
                    },
                ),
                onQueryChange = viewModel::onQueryChanged,
                onSearch = viewModel::submit,
                onClear = viewModel::clearQuery,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        OsuTabs(
            selectedIndex = if (state.tab == SearchTab.SKINS) 1 else 0,
            onSelect = { index -> viewModel.selectTab(if (index == 1) SearchTab.SKINS else SearchTab.BEATMAPS) },
            tabs = listOf(
                stringResource(R.string.search_tab_beatmaps),
                stringResource(R.string.search_tab_skins),
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            when (state.tab) {
                SearchTab.BEATMAPS -> BeatmapResults(
                    state = state,
                    onRetry = viewModel::retry,
                    onRefreshDiscover = { viewModel.loadDiscovery(force = true) },
                    onRefreshSkins = { viewModel.loadSkins(force = true) },
                    onSeeMore = { rail -> onOpenRailDetail(rail.rail.name) },
                    onOpenBeatmapDetail = onOpenBeatmapDetail,
                )
                SearchTab.SKINS -> SkinResults(
                    state = state,
                    onRetry = { viewModel.loadSkins(force = true) },
                    onOpenSkin = onOpenSkinDetail,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BeatmapResults(
    state: SearchUiState,
    onRetry: () -> Unit,
    onRefreshDiscover: () -> Unit,
    onRefreshSkins: () -> Unit,
    onSeeMore: (DiscoverRailData) -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    OsuPullToRefresh(
        isRefreshing = state.isRefreshing || (state.tab == SearchTab.SKINS && state.skinsLoading),
        onRefresh = when {
            state.tab == SearchTab.SKINS -> onRefreshSkins
            state.hasSearched -> onRetry
            else -> onRefreshDiscover
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        if (!state.hasSearched) {
            DiscoverContent(
                state = state,
                onRefresh = onRefreshDiscover,
                onSeeMore = onSeeMore,
                onOpenBeatmapDetail = onOpenBeatmapDetail,
            )
            return@OsuPullToRefresh
        }

        when {
            state.error != null && state.beatmaps.isEmpty() -> {
                ErrorState(
                    message = state.error,
                    isLoading = state.isLoading,
                    onRetry = onRetry,
                )
            }
            state.isLoading && state.beatmaps.isEmpty() -> {
                ScrollableFill { OsuSpinner(size = 40.dp) }
            }
            state.beatmaps.isEmpty() -> {
                ScrollableFill {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        text = stringResource(R.string.search_no_results_beatmaps),
                    )
                }
            }
            else -> {
                LazyColumn(
                    state = rememberLazyListState(),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                ) {
                    items(state.beatmaps, key = { it.id }) { bms ->
                        SectionMapRow(
                            bms = bms,
                            onClick = { onOpenBeatmapDetail(bms.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionMapRow(bms: BeatmapsetDto, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val stars = bms.beatmaps.maxOfOrNull { it.difficultyRating } ?: 0.0
    var expanded by rememberSaveable(bms.id) { mutableStateOf(false) }
    val borderColor = colorScheme.outlineVariant.copy(alpha = 0.45f)
    val shape = RoundedCornerShape(10.dp)
    val mapsByMode = remember(bms.id) {
        GameModes.ALL.associateWith { mode ->
            bms.beatmaps
                .filter { GameModes.keyOf(it.mode) == mode.key }
                .sortedBy { it.difficultyRating }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .animateContentSize(
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(start = 10.dp, end = 2.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MapCoverImage(
                url = bms.covers?.list,
                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(6.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bms.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colorScheme.onSurface,
                )
                Text(
                    bms.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(
                            R.string.beatmap_mapped_by,
                            bms.creator ?: stringResource(R.string.common_unknown),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (stars > 0.0) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.maps_star_format, stars),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                        )
                    }
                }
            }
            if (bms.beatmaps.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                MapModeCounts(counts = GameModes.countsOf(bms.beatmaps))
            }
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (expanded) R.string.beatmap_info_collapse else R.string.beatmap_info_expand,
                    ),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (expanded) 180f else 0f),
                )
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
            ) {
                HorizontalDivider(color = borderColor)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatusBadge(bms.status)
                    GameModes.ALL.forEach { mode ->
                        val maps = mapsByMode[mode].orEmpty()
                        if (maps.isEmpty()) return@forEach

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(mode.iconRes),
                                contentDescription = mode.label,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            if (maps.size > 12) {
                                Text(
                                    "${maps.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    maps.forEach { bm ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 6.dp, height = 12.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(difficultyColor(bm.difficultyRating)),
                                        )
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
