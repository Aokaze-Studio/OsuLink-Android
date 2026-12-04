/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val EaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

@Composable
fun SelectionChip(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    height: Dp = 34.dp,
    labelSize: Int = 13,
    labelMaxLines: Int = 1,
    activeTextColor: Color? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme

    val triAnim = remember { Animatable(if (isActive) 1f else 0f) }
    LaunchedEffect(isActive) {
        triAnim.animateTo(if (isActive) 1f else 0f, tween(300, easing = EaseOutCubic))
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                if (isActive) {
                    colorScheme.primary.copy(alpha = 0.15f)
                } else {
                    colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
                },
            )
            .border(
                width = 1.2.dp,
                color = if (isActive) {
                    colorScheme.primary.copy(alpha = 0.5f)
                } else {
                    colorScheme.outlineVariant.copy(alpha = 0.3f)
                },
                shape = RoundedCornerShape(cornerRadius),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {

        if (triAnim.value > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(triAnim.value)
                    .clip(RoundedCornerShape(cornerRadius))
                    .trianglesLine(
                        scaleAdjust = 0.3f,
                        velocity = 0.6f,
                        spawnRatio = 2f,
                        alpha = 0.5f,
                    ),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            leading?.invoke(this)
            Text(
                label,
                fontSize = labelSize.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = labelMaxLines,
                overflow = TextOverflow.Ellipsis,
                color = when {
                    isActive -> activeTextColor ?: colorScheme.primary
                    else -> colorScheme.onSurfaceVariant
                },
            )
            trailing?.invoke(this)
        }
    }
}
