/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import net.aokaze.osulink.core.haptics.Haptic

@Composable
fun OsuTabs(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    tabs: List<String>,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scrollPx = scrollState.value

    val gap = 12.dp
    val tabPaddingX = 16.dp
    val tabPaddingY = 18.dp
    val gapPx = with(density) { gap.toPx() }
    val paddingXPx = with(density) { tabPaddingX.toPx() }
    val linePx = with(density) { 1.dp.toPx() }.roundToInt()

    val childWidths = remember(tabs.size) { IntArray(tabs.size.coerceAtLeast(1)) }
    var ready by remember(tabs.size) { mutableStateOf(false) }

    val indicatorX = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    val indicatorAnim = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)

    val swallowHorizontal = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset = Offset(available.x, 0f)

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity = Velocity(available.x, 0f)
        }
    }

    fun tabLeftPx(index: Int): Float {
        var x = 0f
        for (k in 0 until index) x += childWidths[k] + gapPx
        return x
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth().nestedScroll(swallowHorizontal)) {
        val viewportPx = constraints.maxWidth.toFloat()
        val childCount = childWidths.size
        val totalWidthPx = childWidths.sum() + gapPx * (childCount - 1).coerceAtLeast(0)
        val scrollable = totalWidthPx > viewportPx

        LaunchedEffect(selectedIndex, ready, scrollable) {
            if (!ready || !scrollable || tabs.isEmpty()) return@LaunchedEffect
            val x = tabLeftPx(selectedIndex)
            val w = childWidths[selectedIndex]
            val current = scrollState.value.toFloat()
            val target = when {
                x < current -> x
                x + w > current + viewportPx -> x + w - viewportPx
                else -> current
            }.coerceIn(0f, (totalWidthPx - viewportPx).coerceAtLeast(0f))
            if (target.toInt() != current.toInt()) {
                scrollState.animateScrollTo(target.roundToInt())
            }
        }

        LaunchedEffect(selectedIndex, ready) {
            if (!ready || tabs.isEmpty()) return@LaunchedEffect
            val x = tabLeftPx(selectedIndex) + paddingXPx
            val w = (childWidths[selectedIndex] - 2 * paddingXPx).coerceAtLeast(0f)
            if (indicatorX.value == 0f && indicatorWidth.value == 0f) {
                indicatorX.snapTo(x)
                indicatorWidth.snapTo(w)
            } else {
                launch { indicatorX.animateTo(x, indicatorAnim) }
                launch { indicatorWidth.animateTo(w, indicatorAnim) }
            }
        }

        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .onSizeChanged {
                                if (childWidths[index] != it.width) {
                                    childWidths[index] = it.width
                                    ready = childWidths.all { w -> w > 0 }
                                }
                            }
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = colorScheme.onSurface),
                                onClick = {
                                    Haptic.perform(context, Haptic.Selection)
                                    onSelect(index)
                                },
                            )
                            .padding(horizontal = tabPaddingX, vertical = tabPaddingY),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                            ),
                            maxLines = 1,
                        )
                    }

                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colorScheme.outlineVariant.copy(alpha = 0.5f)),
            )

            if (ready) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset {
                            IntOffset((indicatorX.value - scrollPx).roundToInt(), -linePx)
                        }
                        .width(with(density) { indicatorWidth.value.toDp() })
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colorScheme.primary),
                )
            }
        }
    }
}
