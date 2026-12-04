/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import net.aokaze.osulink.R

private const val MOVE_PHASE = 0.45f

private const val GROW_PHASE = 0.40f

private const val CONTENT_FADE_FROM = 0.55f
private const val CONTENT_FADE_TO = 0.95f

private const val ICON_FADE_FROM = 0.22f
private const val ICON_FADE_TO = 0.45f

private const val SETTLED_PROGRESS = 0.999f

@Composable
fun SearchMorphOverlay(
    morph: Animatable<Float, AnimationVector1D>,
    fabCenter: Offset,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val pink = colorResource(R.color.osu_pink)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()

            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (morph.value < SETTLED_PROGRESS) {
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
            },
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        val coverDiameter = hypot(screenW, screenH)

        val baseSide = minOf(screenW, screenH).coerceAtLeast(1f)
        val fabDiameter = with(density) { FabDiameter.toPx() }
        val iconSizePx = with(density) { IconSize.toPx() }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(with(density) { baseSide.toDp() })
                .graphicsLayer {
                    val progress = morph.value
                    val move = FastOutSlowInEasing.transform(
                        (progress / MOVE_PHASE).coerceIn(0f, 1f),
                    )
                    val grow = FastOutSlowInEasing.transform(
                        ((progress - MOVE_PHASE) / GROW_PHASE).coerceIn(0f, 1f),
                    )
                    val centerX = fabCenter.x + (screenW / 2f - fabCenter.x) * move
                    val centerY = fabCenter.y + (screenH / 2f - fabCenter.y) * move
                    val diameter = fabDiameter + (coverDiameter - fabDiameter) * grow
                    val scale = diameter / baseSide

                    alpha = if (progress >= SETTLED_PROGRESS) 0f else 1f
                    scaleX = scale
                    scaleY = scale
                    translationX = centerX - screenW / 2f
                    translationY = centerY - screenH / 2f
                }
                .clip(CircleShape)
                .background(pink),
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(IconSize)
                .graphicsLayer {
                    val progress = morph.value
                    val move = FastOutSlowInEasing.transform(
                        (progress / MOVE_PHASE).coerceIn(0f, 1f),
                    )
                    val centerX = fabCenter.x + (screenW / 2f - fabCenter.x) * move
                    val centerY = fabCenter.y + (screenH / 2f - fabCenter.y) * move

                    alpha = ((ICON_FADE_TO - progress) / (ICON_FADE_TO - ICON_FADE_FROM))
                        .coerceIn(0f, 1f)
                    translationX = centerX - iconSizePx / 2f
                    translationY = centerY - iconSizePx / 2f
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_osu_nav_search),
                contentDescription = null,
                tint = colorResource(R.color.osu_white),
                modifier = Modifier.size(30.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val progress = morph.value
                    alpha = FastOutSlowInEasing.transform(
                        ((progress - CONTENT_FADE_FROM) / (CONTENT_FADE_TO - CONTENT_FADE_FROM))
                            .coerceIn(0f, 1f),
                    )
                },
        ) {
            content()
        }
    }
}

private val FabDiameter = 64.dp

private val IconSize = 30.dp
