/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.carousel

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import net.aokaze.osulink.ui.components.anim.rememberScreenAnimationsEnabled

@Composable
fun AutoScrollPager(
    pageCount: Int,
    height: Dp,
    modifier: Modifier = Modifier,
    intervalMs: Long = 7_000L,
    content: @Composable (page: Int) -> Unit,
) {
    if (pageCount <= 0) return

    val colorScheme = MaterialTheme.colorScheme
    val animationsEnabled = rememberScreenAnimationsEnabled()
    val pagerState = rememberPagerState(pageCount = { pageCount })

    LaunchedEffect(pagerState.settledPage, pageCount, animationsEnabled, intervalMs) {
        if (!animationsEnabled || pageCount <= 1) return@LaunchedEffect
        delay(intervalMs)
        if (!pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage((pagerState.settledPage + 1) % pageCount)
        }
    }

    Column(modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) { page ->
            content(page)
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pageCount) { index ->
                val selected = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (selected) 16.dp else 6.dp,
                    label = "autoPagerDotWidth",
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(dotWidth)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                colorScheme.primary
                            } else {
                                colorScheme.outlineVariant.copy(alpha = 0.6f)
                            },
                        ),
                )
            }
        }
    }
}
