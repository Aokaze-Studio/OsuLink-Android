/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OsuPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    threshold: Dp = DefaultThreshold,
    content: @Composable BoxScope.() -> Unit,
) {
    val state: PullToRefreshState = rememberPullToRefreshState()

    Box(
        modifier = modifier.pullToRefresh(
            isRefreshing = isRefreshing,
            state = state,
            enabled = enabled && !isRefreshing,
            threshold = threshold,
            onRefresh = onRefresh,
        ),
    ) {
        content()
        PullRefreshIndicator(
            state = state,
            isRefreshing = isRefreshing,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PullRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val fraction = if (isRefreshing) 1f else state.distanceFraction.coerceIn(0f, 1f)
    if (fraction <= 0.01f) return

    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .graphicsLayer {
                val travel = 46.dp.toPx()
                translationY = travel * fraction - travel
                alpha = (fraction * 2.5f).coerceIn(0f, 1f)
                val scale = 0.7f + 0.3f * fraction
                scaleX = scale
                scaleY = scale
            }
            .size(38.dp)
            .clip(CircleShape)
            .background(colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (isRefreshing) {
            OsuSpinner(size = 22.dp, withBox = false)
        } else {
            OsuProgressRing(
                progress = fraction,
                modifier = Modifier.size(26.dp),
                color = colorScheme.primary,
                trackColor = colorScheme.surfaceContainerHighest,
                strokeWidth = 2.5.dp,
            )
        }
    }
}

private val DefaultThreshold = 120.dp
