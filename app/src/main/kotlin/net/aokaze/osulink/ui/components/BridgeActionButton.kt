/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import net.aokaze.osulink.R

internal enum class BridgeDockState {
    PAIR,
    DOWNLOAD,
    DOWNLOADING,
    EXPORT,
    IMPORTING,
    DONE,
    DISCONNECTED,
}

@Composable
internal fun BridgeActionButton(
    state: BridgeDockState,
    progress: Float,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
) {
    val colorScheme = MaterialTheme.colorScheme
    ActionCircle(
        size = size,
        container = colorScheme.surfaceContainerHighest,
        content = colorScheme.primary,
        progress = progress,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
            label = "bridgeDockIcon",
        ) { current ->
            when (current) {
                BridgeDockState.DOWNLOAD -> Icon(
                    Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.beatmap_bridge_download),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )

                BridgeDockState.DOWNLOADING -> Text(
                    text = String.format(
                        Locale.US,
                        "%04.1f%%",
                        progress.coerceIn(0f, 1f) * 100f,
                    ),
                    color = colorScheme.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                BridgeDockState.DISCONNECTED, BridgeDockState.PAIR -> Icon(
                    painterResource(R.drawable.ic_osu_pairing),
                    contentDescription = stringResource(R.string.beatmap_bridge_disconnected),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                BridgeDockState.EXPORT -> Icon(
                    Icons.Rounded.FileUpload,
                    contentDescription = stringResource(R.string.beatmap_bridge_import),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                BridgeDockState.IMPORTING -> OsuSpinner(size = 20.dp)
                BridgeDockState.DONE -> Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.beatmap_bridge_imported),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
internal fun ActionCircle(
    size: Dp,
    container: Color,
    content: Color,
    progress: Float,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.7f)
            .clip(CircleShape)
            .background(container)
            .drawWithContent {
                drawContent()
                val fraction = progress.coerceIn(0f, 1f)
                if (fraction > 0.001f) {
                    val stroke = 3.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
                    drawArc(
                        color = content.copy(alpha = 0.18f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = content.copy(alpha = 0.85f),
                        startAngle = -90f,
                        sweepAngle = 360f * fraction,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}
