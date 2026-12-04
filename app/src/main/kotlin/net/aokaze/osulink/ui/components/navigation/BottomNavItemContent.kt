/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.aokaze.osulink.R
import net.aokaze.osulink.ui.components.trianglesLine

internal val BarHeight = 80.dp

internal val NavPillWidth = 34.dp
internal val NavPillHeight = 38.dp
internal val NavPillShape = RoundedCornerShape(20.dp)
internal val NavPillInnerShape = RoundedCornerShape(18.dp)
internal val BarCorner = 16.dp
internal val FabDiameter = 64.dp
internal val NotchGap = 6.dp

internal val FabDrop = 12.dp

internal val FabOffset = -(FabDiameter / 2 - FabDrop)

internal val NotchRadius = FabDiameter / 2 + NotchGap

internal val NotchDiameter = NotchRadius * 2

@Composable
internal fun NavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val iconColor = if (isSelected) colorResource(R.color.osu_pink) else colorScheme.onSurfaceVariant

    val anim = remember { Animatable(if (isSelected) 1f else 0f) }
    LaunchedEffect(isSelected) {
        if (isSelected) {
            anim.animateTo(1f, tween(300, easing = NavEaseOutCubic))
        } else {
            anim.animateTo(0f, tween(300, easing = NavEaseOutCubic))
        }
    }
    val t = anim.value

    val pillScale = remember { Animatable(if (isSelected) 1f else 0f) }
    LaunchedEffect(isSelected) {
        if (isSelected) {
            pillScale.animateTo(1f, tween(300, easing = NavEaseOutBack))
        } else {
            pillScale.animateTo(0f, tween(300, easing = NavEaseOutCubic))
        }
    }

    val isHome = item.iconRes == R.drawable.ic_osu_nav_home
    val isBeatmapsets = item.iconRes == R.drawable.ic_osu_nav_beatmapsets
    val isRankings = item.iconRes == R.drawable.ic_osu_nav_rankings
    val isSettings = item.iconRes == R.drawable.ic_osu_nav_settings

    val roofY = remember { Animatable(0f) }
    val baseY = remember { Animatable(0f) }
    val tilt = remember { Animatable(0f) }
    val noteTilt = remember { Animatable(0f) }
    val jumpY = remember { Animatable(0f) }
    val rankY0 = remember { Animatable(0f) }
    val rankY1 = remember { Animatable(0f) }
    val rankY2 = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }

    LaunchedEffect(isSelected) {
        if (isSelected) {
            when {
                isHome -> {
                    launch {
                        roofY.animateTo(
                            targetValue = 0f,
                            animationSpec = keyframes {
                                durationMillis = 480
                                -14f at 120 using EaseOut
                                2f at 240 using EaseOutBounce
                                0f at 480
                            },
                        )
                    }
                    baseY.animateTo(
                        targetValue = 0f,
                        animationSpec = keyframes {
                            durationMillis = 480
                            6f at 120 using EaseOut
                            -1f at 240 using EaseOutBounce
                            0f at 480
                        },
                    )
                }
                isBeatmapsets -> {
                    noteTilt.animateTo(
                        targetValue = 0f,
                        animationSpec = keyframes {
                            durationMillis = 520
                            -16f at 130 using EaseOut
                            16f at 260 using EaseOut
                            -6f at 390 using EaseOut
                            0f at 520 using EaseOutBounce
                        },
                    )
                }
                isRankings -> {
                    launch {
                        delay(0)
                        rankY0.animateTo(0f, keyframes {
                            durationMillis = 420
                            -12f at 100 using EaseOut
                            3f at 210 using EaseOutBounce
                            0f at 420
                        })
                    }
                    launch {
                        delay(90)
                        rankY1.animateTo(0f, keyframes {
                            durationMillis = 420
                            -12f at 100 using EaseOut
                            3f at 210 using EaseOutBounce
                            0f at 420
                        })
                    }
                    launch {
                        delay(180)
                        rankY2.animateTo(0f, keyframes {
                            durationMillis = 420
                            -12f at 100 using EaseOut
                            3f at 210 using EaseOutBounce
                            0f at 420
                        })
                    }
                }
                isSettings -> {
                    spin.snapTo(0f)
                    spin.animateTo(360f, tween(420, easing = NavEaseOutCubic))
                    spin.snapTo(0f)
                }
            }
        } else {
            roofY.snapTo(0f)
            baseY.snapTo(0f)
            tilt.snapTo(0f)
            noteTilt.snapTo(0f)
            jumpY.snapTo(0f)
            rankY0.snapTo(0f)
            rankY1.snapTo(0f)
            rankY2.snapTo(0f)
            spin.snapTo(0f)
        }
    }

    val labelAlpha = if (t <= 0.15f) 0f else (t - 0.15f) / 0.85f

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(bottom = 4.dp)
            .offset(y = ((1f - t) * 4f - 4f).dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = NavPillWidth)
                .height(NavPillHeight)
                .clip(NavPillShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = NavPillWidth)
                    .height(NavPillHeight - 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(pillScale.value)
                        .clip(NavPillInnerShape)
                        .background(
                            if (isSelected) {
                                colorResource(R.color.osu_pink).copy(alpha = 0.2f)
                            } else {
                                Color.Transparent
                            },
                        ),
                )
                if (t > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(NavPillInnerShape)
                            .alpha(t)
                            .trianglesLine(
                                scaleAdjust = 0.35f,
                                velocity = 0.6f,
                                spawnRatio = 3.5f,
                                alpha = 0.6f,
                            ),
                    )
                }
            }
            when {
                isHome -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_home_roof),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (roofY.value - t * 3f).dp),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_home_base),
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (baseY.value - t * 3f).dp),
                    )
                }
                isRankings -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_rankings_0),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (rankY0.value - t * 3f).dp),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_rankings_1),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (rankY1.value - t * 3f).dp),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_rankings_2),
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (rankY2.value - t * 3f).dp),
                    )
                }
                isBeatmapsets -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_beatmapsets_base),
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(28.dp),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_osu_nav_beatmapsets_note),
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .rotate(noteTilt.value),
                    )
                }
                else -> {
                    Icon(
                        painter = painterResource(if (isSelected) item.selectedIconRes else item.iconRes),
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier
                            .size(28.dp)
                            .offset(y = (-t * 3f).dp)
                            .rotate(if (isSettings) spin.value else 0f),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 72.dp)
                .heightIn(min = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                item.label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = iconColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = ((1f - t) * 12f).dp)
                    .alpha(labelAlpha),
            )
        }
    }
}

internal val NavEaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)
internal val NavEaseOutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1.0f)
