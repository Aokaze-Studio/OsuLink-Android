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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import net.aokaze.osulink.core.util.formatScore
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.feature.maps.MapsTabState
import net.aokaze.osulink.ui.components.EmptyState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.GradeBadge
import net.aokaze.osulink.ui.components.MapCoverImage
import net.aokaze.osulink.ui.components.OsuPullToRefresh
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScrollableFill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScoreTabContent(
    state: MapsTabState<ScoreDto>,
    listState: LazyListState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
    showPp: Boolean = false,
) {

    LaunchedEffect(listState, state.items.size) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        }
            .distinctUntilChanged()
            .collect { lastVisible ->
                if (lastVisible >= state.items.size - 3) onLoadMore()
            }
    }
    val colorScheme = MaterialTheme.colorScheme

    OsuPullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {

            state.isLoading && state.items.isEmpty() -> ScrollableFill {
                OsuSpinner(size = 36.dp)
            }
            state.error != null && state.items.isEmpty() -> {
                ErrorState(
                    message = state.error!!,
                    isLoading = state.isLoading || state.isRefreshing,

                    onRetry = { RootRefresh.request() },
                )
            }
            state.items.isEmpty() -> ScrollableFill {
                EmptyState(
                    icon = Icons.Rounded.MusicNote,
                    text = stringResource(
                        if (showPp) R.string.maps_no_best else R.string.maps_no_recent,
                    ),
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(
                        items = state.items,
                        key = { _, score -> score.id },
                    ) { index, score ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                            )
                        }
                        ScoreCard(
                            score = score,
                            showPp = showPp,
                            onOpen = { onOpenBeatmapDetail(it) },
                        )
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
}

@Composable
internal fun ScoreCard(
    score: ScoreDto,
    showPp: Boolean,
    onOpen: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bms = score.beatmapset
    val bmsId = bms?.id
    val scoreVal = if (score.totalScore > 0) score.totalScore else score.score
    val rank = score.rank ?: "?"
    val title = bms?.title ?: stringResource(R.string.common_unknown)
    val artist = bms?.artist ?: stringResource(R.string.common_unknown)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = bmsId != null) { bmsId?.let(onOpen) },
        shape = RectangleShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = colorScheme.onSurface,
        ),
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            MapCoverImage(
                url = bms?.covers?.card2x ?: bms?.covers?.card ?: bms?.covers?.list,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${stringResource(R.string.maps_by)} $artist",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${formatScore(scoreVal)} ${stringResource(R.string.maps_pts)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colorScheme.primary,
                        maxLines = 1,
                    )
                    if (score.accuracy > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            String.format("%.2f%%", score.accuracy * 100),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    if (score.maxCombo > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${score.maxCombo}x",
                            fontSize = 10.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    score.mods.take(4).forEach { m ->
                        Spacer(Modifier.width(3.dp))
                        Text(
                            m,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                }
                if (showPp && score.pp != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                                                        stringResource(R.string.pp_value_format, score.pp.toInt()),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))

            GradeBadge(rank = rank, height = 26.dp)
        }
    }
}
