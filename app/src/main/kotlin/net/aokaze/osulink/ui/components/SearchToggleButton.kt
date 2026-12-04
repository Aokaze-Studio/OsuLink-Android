/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R

private val EaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

@Composable
fun SearchToggleButton(
    isOpen: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val anim = remember { Animatable(if (isOpen) 1f else 0f) }
    LaunchedEffect(isOpen) {
        anim.animateTo(
            if (isOpen) 1f else 0f,
            tween(250, easing = EaseOutCubic),
        )
    }
    val t = anim.value

        Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = onToggle, modifier = Modifier.size(40.dp)) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.rankings_search_hint),
                    tint = colorScheme.onSurface,
                    modifier = Modifier
                        .size(24.dp)
                        .alpha(1f - t)
                        .rotate(t * 180f)
                        .scale(1f - 0.15f * t),
                )
                Icon(
                    Icons.Rounded.ArrowUpward,
                    contentDescription = stringResource(R.string.search_close),
                    tint = colorScheme.primary,
                    modifier = Modifier
                        .size(24.dp)
                        .alpha(t)
                        .scale(0.85f + 0.15f * t),
                )
            }
        }
    }
}
