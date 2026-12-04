/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.maps.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import net.aokaze.osulink.R
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.feature.maps.MapsTabState
import net.aokaze.osulink.ui.components.EmptyState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.MapCoverImage
import net.aokaze.osulink.ui.components.MapModeCounts
import net.aokaze.osulink.ui.components.OsuPullToRefresh
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScrollableFill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MostPlayedTabContent(
    state: MapsTabState<MostPlayedBeatmapDto>,
    listState: LazyListState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    LaunchedEffect(listState, state.items.size) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (lastVisible >= state.items.size - 3) onLoadMore()
            }
    }

    OsuPullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {

            state.isLoading && state.items.isEmpty() -> ScrollableFill {
                OsuSpinner(size = 36.dp)
            }
            state.error != null && state.items.isEmpty() ->
                ErrorState(
                    message = state.error!!,
                    isLoading = state.isLoading || state.isRefreshing,
                    onRetry = { RootRefresh.request() },
                )
            state.items.isEmpty() -> ScrollableFill {
                EmptyState(
                    icon = Icons.Rounded.Repeat,
                    text = stringResource(R.string.maps_no_most_played),
                )
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 0.dp, top = 12.dp, end = 0.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(
                    items = state.items,
                    key = { _, item -> item.beatmapId },
                ) { index, item ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { item.beatmapset?.id?.let(onOpenBeatmapDetail) },
                        shape = RectangleShape,
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent,
                            contentColor = colorScheme.onSurface,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MapCoverImage(
                                url = item.beatmapset?.covers?.list,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.beatmapset?.title ?: stringResource(R.string.common_unknown),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Medium,
                                )
                                val artist = item.beatmapset?.artist
                                    ?: stringResource(R.string.common_unknown)
                                Text(
                                    "${stringResource(R.string.maps_by)} $artist",
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = colorScheme.primary.copy(alpha = 0.8f),
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                "${item.count}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (state.hasMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            OsuSpinner(size = 28.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FavouriteTabContent(
    state: MapsTabState<BeatmapsetDto>,
    listState: LazyListState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    LaunchedEffect(listState, state.items.size) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (lastVisible >= state.items.size - 3) onLoadMore()
            }
    }

    OsuPullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {

            state.isLoading && state.items.isEmpty() -> ScrollableFill {
                OsuSpinner(size = 36.dp)
            }
            state.error != null && state.items.isEmpty() ->
                ErrorState(
                    message = state.error!!,
                    isLoading = state.isLoading || state.isRefreshing,
                    onRetry = { RootRefresh.request() },
                )
            state.items.isEmpty() -> ScrollableFill {
                EmptyState(
                    icon = Icons.Rounded.FavoriteBorder,
                    text = stringResource(R.string.maps_no_favourites),
                )
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 0.dp, top = 12.dp, end = 0.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(
                    items = state.items,
                    key = { _, bms -> bms.id },
                ) { index, bms ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { bms.id.let(onOpenBeatmapDetail) },
                        shape = RectangleShape,
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent,
                            contentColor = colorScheme.onSurface,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MapCoverImage(
                                url = bms.covers?.list,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    bms.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    "${stringResource(R.string.maps_by)} ${bms.artist}",
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (bms.beatmaps.isNotEmpty()) {
                                Spacer(Modifier.width(10.dp))
                                MapModeCounts(counts = GameModes.countsOf(bms.beatmaps))
                            }
                            Spacer(Modifier.width(10.dp))
                            val star = bms.beatmaps.firstOrNull()?.difficultyRating
                            Text(
                                stringResource(R.string.maps_star_format, star ?: 0.0),
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
                if (state.hasMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            OsuSpinner(size = 28.dp)
                        }
                    }
                }
            }
        }
    }
}
