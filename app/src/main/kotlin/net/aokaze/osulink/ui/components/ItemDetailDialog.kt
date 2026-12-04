/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import net.aokaze.osulink.R

private const val ENTER_MILLIS = 640
private const val EXIT_MILLIS = 140

@Composable
fun ItemDetailDialog(
    title: String?,
    description: String,
    dateText: String?,
    achieved: Boolean,
    imageContent: @Composable () -> Unit,
    onDismiss: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }
    var closing by remember { mutableStateOf(false) }

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                exit.animateTo(0f, tween(EXIT_MILLIS, easing = FastOutSlowInEasing))
                onDismiss()
            }
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(ENTER_MILLIS, easing = FastOutSlowInEasing))
    }

    Dialog(
        onDismissRequest = close,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
        ),
    ) {
        val interaction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = exit.value
                    val s = 0.94f + 0.06f * exit.value
                    scaleX = s
                    scaleY = s
                }
                .drawBehind {
                    drawRect(Color.Black.copy(alpha = 0.86f * progress.value))
                }
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = close,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = {},
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                if (title != null) {
                    Text(
                        title,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 28.dp)
                            .graphicsLayer {
                            val t = phase(progress.value, 0.16f, 0.30f)
                            alpha = t
                            translationY = (1f - t) * 14.dp.toPx()
                        },
                    )
                    Spacer(Modifier.height(16.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(248.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val p = progress.value
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val primary = colorScheme.primary
                        val radius = 96.dp.toPx()
                        val lineT = phase(p, 0.04f, 0.46f)
                        if (lineT > 0f) {
                            val lineY = center.y
                            val head = size.width * lineT
                            val fadeHalf = 62.dp.toPx().coerceAtMost(size.width * 0.45f)
                            val fadeStart = 0.5f - fadeHalf / size.width
                            val fadeEnd = 0.5f + fadeHalf / size.width

                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0f to primary.copy(alpha = 0.16f * lineT),
                                        fadeStart to primary.copy(alpha = 0.16f * lineT),
                                        0.5f to Color.Transparent,
                                        fadeEnd to primary.copy(alpha = 0.16f * lineT),
                                        1f to primary.copy(alpha = 0.16f * lineT),
                                    ),
                                    startX = 0f,
                                    endX = size.width,
                                ),
                                start = Offset(0f, lineY),
                                end = Offset(size.width, lineY),
                                strokeWidth = 1.dp.toPx(),
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0f to primary.copy(alpha = 0.85f),
                                        fadeStart to primary.copy(alpha = 0.85f),
                                        0.5f to Color.Transparent,
                                        fadeEnd to primary.copy(alpha = 0.85f),
                                        1f to primary.copy(alpha = 0.85f),
                                    ),
                                    startX = 0f,
                                    endX = size.width,
                                ),
                                start = Offset(0f, lineY),
                                end = Offset(head, lineY),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        drawCircle(
                            color = primary.copy(alpha = 0.12f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        val circleT = phase(p, 0.12f, 0.55f)
                        if (circleT > 0f) {
                            drawArc(
                                color = primary.copy(alpha = 0.85f),
                                startAngle = -90f,
                                sweepAngle = 360f * circleT,
                                useCenter = false,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                ),
                            )
                        }

                        val glowT = phase(p, 0.34f, 0.28f)
                        val glowSettle = 1f - 0.55f * phase(p, 0.62f, 0.34f)
                        val glowAlpha = glowT * glowSettle
                        if (glowAlpha > 0.01f) {
                            val glowRadius = radius * 1.55f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.30f * glowAlpha),
                                        primary.copy(alpha = 0.20f * glowAlpha),
                                        Color.Transparent,
                                    ),
                                    center = center,
                                    radius = glowRadius,
                                ),
                                radius = glowRadius,
                                center = center,
                            )
                        }

                        val flash = phase(p, 0.44f, 0.10f) *
                            (1f - phase(p, 0.54f, 0.20f))
                        if (flash > 0.01f) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f * flash),
                                radius = radius * (0.55f + 0.35f * flash),
                                center = center,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .graphicsLayer {
                                val t = phase(progress.value, 0.48f, 0.30f)
                                alpha = t
                                val scale = 0.84f + 0.16f * t
                                scaleX = scale
                                scaleY = scale
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        imageContent()
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (description.isNotEmpty()) {
                    Text(
                        description,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 28.dp)
                            .graphicsLayer {
                                val t = phase(progress.value, 0.58f, 0.30f)
                                alpha = t
                                translationY = (1f - t) * 10.dp.toPx()
                            },
                    )
                } else {
                    Text(
                        stringResource(R.string.medal_no_description),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            fontStyle = FontStyle.Italic,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 28.dp)
                            .graphicsLayer {
                                val t = phase(progress.value, 0.58f, 0.30f)
                                alpha = t
                                translationY = (1f - t) * 10.dp.toPx()
                            },
                    )
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .graphicsLayer {
                            val t = phase(progress.value, 0.66f, 0.26f)
                            alpha = t
                            translationY = (1f - t) * 8.dp.toPx()
                        }
                        .drawBehind {
                            drawRect(
                                if (achieved) {
                                    colorScheme.primary.copy(alpha = 0.08f)
                                } else {
                                    colorScheme.onSurfaceVariant.copy(alpha = 0.10f)
                                },
                            )
                        }
                        .trianglesLine(alpha = 0.18f, scaleAdjust = 0.3f, spawnRatio = 2f)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    when {
                        !achieved -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                stringResource(R.string.medal_not_achieved),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }

                        dateText != null -> Text(
                            dateText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            ),
                        )

                        else -> Text(
                            stringResource(R.string.medal_achieved),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                Surface(
                    onClick = close,
                    shape = RoundedCornerShape(50),
                    color = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    modifier = Modifier
                        .widthIn(min = 172.dp)
                        .graphicsLayer {
                            val t = phase(progress.value, 0.74f, 0.26f)
                            alpha = t
                            val scale = 0.94f + 0.06f * t
                            scaleX = scale
                            scaleY = scale
                        },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .trianglesLine(alpha = 0.4f, scaleAdjust = 0.55f, spawnRatio = 2.5f)
                            .height(46.dp)
                            .padding(horizontal = 32.dp),
                    ) {
                        Text(
                            stringResource(R.string.medal_close),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

private fun phase(progress: Float, start: Float, duration: Float): Float =
    ((progress - start) / duration).coerceIn(0f, 1f)
