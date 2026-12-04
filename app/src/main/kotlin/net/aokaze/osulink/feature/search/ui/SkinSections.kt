/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.search.SearchUiState
import net.aokaze.osulink.ui.components.EmptyState
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.OsuPullToRefresh
import net.aokaze.osulink.ui.components.ScrollableFill

@Composable
internal fun SkinResults(
    state: SearchUiState,
    onRetry: () -> Unit,
    onOpenSkin: (SkinDto) -> Unit,
) {
    val query = state.skinQuery.trim()
    val skins = remember(state.skins, query) {
        if (query.isEmpty()) {
            state.skins
        } else {
            state.skins.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.author?.contains(query, ignoreCase = true) == true
            }
        }
    }

    OsuPullToRefresh(
        isRefreshing = state.skinsLoading && state.skins.isNotEmpty(),
        onRefresh = onRetry,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            state.skinsLoading && state.skins.isEmpty() -> SkinLoadingGrid()

            state.skinsError != null && state.skins.isEmpty() -> ErrorState(
                message = state.skinsError,
                isLoading = false,
                onRetry = onRetry,
            )

            skins.isEmpty() -> ScrollableFill {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    text = stringResource(R.string.search_no_results_skins),
                )
            }

            else -> {
                val rows = remember(skins) { skins.chunked(2) }
                LazyColumn(
                    state = rememberLazyListState(),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(rows, key = { row -> "skins-${row.first().slug}" }) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { skin ->
                                SkinCard(
                                    skin = skin,
                                    onClick = { onOpenSkin(skin) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinCard(
    skin: SkinDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1200f / 630f)
                    .background(colorScheme.surfaceContainerHighest),
            ) {

                AsyncImage(
                    model = skin.previewUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                skin.uses?.let { uses ->
                    Text(
                        text = formatUses(uses),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .height(72.dp)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = skin.name,
                    color = colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = skin.author ?: stringResource(R.string.common_unknown),
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (skin.modes.isNotEmpty()) {
                    Text(
                        text = skin.modes.joinToString(" · "),
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinLoadingGrid() {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "skinSkeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skinSkeletonAlpha",
    )
    val placeholder = colorScheme.surfaceContainerHighest.copy(alpha = alpha)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false,
    ) {
        items(4, key = { "skin-skeleton-$it" }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(2) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1200f / 630f)
                                    .background(placeholder),
                            )
                            Column(
                                modifier = Modifier
                                    .height(72.dp)
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.86f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(placeholder),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.58f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(placeholder.copy(alpha = alpha * 0.75f)),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.4f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(placeholder.copy(alpha = alpha * 0.6f)),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatUses(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fm", value / 1_000_000.0)
    value >= 1_000 -> String.format(Locale.getDefault(), "%.1fk", value / 1_000.0)
    else -> value.toString()
}
