/* MIT License
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.feature.search.DiscoverRail
import net.aokaze.osulink.feature.search.DiscoverRailData
import net.aokaze.osulink.feature.search.SearchUiState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.MapCoverImage
import net.aokaze.osulink.ui.components.MapModeCounts
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScrollableFill
import net.aokaze.osulink.ui.components.carousel.AutoScrollPager

private const val RailPreviewCount = 7
private const val HeroPageCount = 7

@Composable
internal fun DiscoverContent(
    state: SearchUiState,
    onRefresh: () -> Unit,
    onSeeMore: (DiscoverRailData) -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    when {
        state.discoverRails.isEmpty() && state.discoverError != null -> {
            ErrorState(
                message = state.discoverError,
                isLoading = state.discoverLoading,
                onRetry = onRefresh,
            )
        }
        state.discoverRails.isEmpty() -> ScrollableFill {
            OsuSpinner(size = 40.dp)
        }
        else -> {
            LazyColumn(
                state = rememberLazyListState(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val heroItems = state.discoverRails.firstOrNull()?.items
                    ?.take(HeroPageCount)
                    .orEmpty()
                if (heroItems.isNotEmpty()) {
                    item(key = "hero") {
                        DiscoverHeroPager(
                            items = heroItems,
                            onOpen = onOpenBeatmapDetail,
                        )
                    }
                }
                state.discoverRails.forEach { rail -> item(key = "title-${rail.rail.name}") {
                    RailHeader(stringResource(railTitleRes(rail.rail)))
                }
                    item(key = "rail-${rail.rail.name}") {
                        LazyRow(
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items(
                                rail.items.take(RailPreviewCount),
                                key = { "${rail.rail.name}-${it.id}" },
                            ) { bms ->
                                RailCard(
                                    bms = bms,
                                    onClick = { onOpenBeatmapDetail(bms.id) },
                                )
                            }
                            if (rail.items.size > RailPreviewCount) {
                                item(key = "more-${rail.rail.name}") {
                                    SeeMoreCard(onClick = { onSeeMore(rail) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun railTitleRes(rail: DiscoverRail): Int = when (rail) {
    DiscoverRail.NEW -> R.string.search_new_maps
    DiscoverRail.RECOMMENDED -> R.string.search_recommended
    DiscoverRail.POPULAR -> R.string.search_popular
}

@Composable
private fun DiscoverHeroPager(items: List<BeatmapsetDto>, onOpen: (Int) -> Unit) {
    AutoScrollPager(
        pageCount = items.size,
        height = 196.dp,
        intervalMs = 10_000L,
    ) { page ->
        val bms = items[page]
        DiscoverHero(bms = bms, onClick = { onOpen(bms.id) })
    }
}

@Composable
private fun SeeMoreCard(onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(84.dp)
            .heightIn(min = 112.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.search_see_more),
            maxLines = 2,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            color = colorScheme.onSurface,
        )
    }
}

@Composable
private fun RailHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
private fun RailCard(bms: BeatmapsetDto, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MapCoverImage(
                url = bms.covers?.card ?: bms.covers?.list,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                        ),
                    ),
            )
            MapModeCounts(
                counts = GameModes.countsOf(bms.beatmaps),
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                contentColor = Color.White,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            ) {
                Text(
                    bms.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    color = Color.White,
                )
                Text(
                    bms.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun DiscoverHero(bms: BeatmapsetDto, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
            ),
    ) {
        MapCoverImage(
            url = bms.covers?.cover ?: bms.covers?.card,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                    ),
                ),
        )
        MapModeCounts(
            counts = GameModes.countsOf(bms.beatmaps),
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
            contentColor = Color.White,
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        ) {
            Text(
                bms.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                bms.artist,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
