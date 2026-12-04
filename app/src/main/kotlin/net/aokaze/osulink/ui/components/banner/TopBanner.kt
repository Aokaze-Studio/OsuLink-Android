/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.banner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class BannerStyle(
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector,
)

data class BannerMessage(val text: String, val style: BannerStyle, val id: Long = 0L)

@Stable
class BannerQueueState internal constructor() {
    var current by mutableStateOf<BannerMessage?>(null)
        private set
    private var nextId = 0L

    fun show(message: String, style: BannerStyle) {
        if (message.isBlank()) return

        nextId += 1
        current = BannerMessage(message, style, nextId)
    }

    internal fun dismiss(message: BannerMessage) {
        if (current === message) current = null
    }
}

val LocalBannerQueue = compositionLocalOf<BannerQueueState?> { null }

@Composable
fun rememberBannerQueue(): BannerQueueState =
    LocalBannerQueue.current ?: remember { BannerQueueState() }

@Composable
fun bannerInfoStyle(): BannerStyle {
    val colorScheme = MaterialTheme.colorScheme
    return BannerStyle(
        containerColor = colorScheme.secondaryContainer,
        contentColor = colorScheme.onSecondaryContainer,
        icon = Icons.Filled.Info,
    )
}

@Composable
fun bannerErrorStyle(): BannerStyle {
    val colorScheme = MaterialTheme.colorScheme
    return BannerStyle(
        containerColor = colorScheme.errorContainer,
        contentColor = colorScheme.onErrorContainer,
        icon = Icons.Filled.Warning,
    )
}

@Composable
fun BannerHost(state: BannerQueueState, modifier: Modifier = Modifier) {
    val message = state.current
    TopBanner(
        message = message?.text,
        style = message?.style ?: BannerStyle(
            containerColor = Color.Transparent,
            contentColor = Color.Transparent,
            icon = Icons.Filled.Info,
        ),
        messageId = message?.id,
        onDismiss = { message?.let(state::dismiss) },
        autoDismiss = true,
        modifier = modifier,
    )
}

private const val DROP_MS = 340
private const val EXPAND_MS = 760
private const val SHRINK_MS = 680
private const val RISE_MS = 340
private val COLLAPSED_DIAMETER = 42.dp
private val PILL_EASING = CubicBezierEasing(0.33f, 0f, 0.18f, 1f)
private const val TEXT_FADE_START = 0.15f
private const val TEXT_FADE_END = 0.70f
private const val COLOR_FADE_MS = 320
private const val RELAXED_MS = 420

@Composable
fun TopBanner(
    message: String?,
    onDismiss: () -> Unit,
    style: BannerStyle,
    modifier: Modifier = Modifier,
    autoDismiss: Boolean = true,
    messageId: Long? = null,
) {
    var visible by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    var displayedMessage by remember { mutableStateOf(message ?: "") }
    var displayedStyle by remember { mutableStateOf(style) }
    var closeJob by remember { mutableStateOf<Job?>(null) }

    val icon: ImageVector = displayedStyle.icon

    val animatedContainer = animateColorAsState(
        targetValue = displayedStyle.containerColor,
        animationSpec = tween(COLOR_FADE_MS, easing = FastOutSlowInEasing),
        label = "TopBannerContainerColor",
    )
    val animatedContent = animateColorAsState(
        targetValue = displayedStyle.contentColor,
        animationSpec = tween(COLOR_FADE_MS, easing = FastOutSlowInEasing),
        label = "TopBannerContentColor",
    )

    val scope = rememberCoroutineScope()

    val progress: State<Float> = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (expanded) EXPAND_MS else SHRINK_MS,
            easing = PILL_EASING,
        ),
        label = "TopBannerPillProgress",
    )

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            expanded = false
            closeJob = scope.launch {
                delay(SHRINK_MS.toLong())
                visible = false
                delay(RISE_MS.toLong())
                onDismiss()
            }
        }
    }

    val finishHold: () -> Unit = {
        if (!closing && autoDismiss) close()
    }

    LaunchedEffect(message, messageId, style, autoDismiss) {
        if (message == null) {
            if (visible && !closing) close()
            return@LaunchedEffect
        }

        closeJob?.cancel()
        closeJob = null
        closing = false

        if (!visible) {
            displayedMessage = message
            displayedStyle = style
            visible = true
            expanded = false
            closing = false
            delay(DROP_MS.toLong())
            expanded = true
            delay(EXPAND_MS.toLong())
            if (autoDismiss) {
                delay(holdMillis(message))
                finishHold()
            }
        } else {

            closing = false
            expanded = true
            displayedMessage = message
            displayedStyle = style
            delay(RELAXED_MS.toLong())
            if (autoDismiss) {
                delay(holdMillis(message))
                finishHold()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = tween(DROP_MS, easing = FastOutSlowInEasing),
            ) + fadeIn(tween(DROP_MS)),
            exit = slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(RISE_MS, easing = FastOutSlowInEasing),
            ) + fadeOut(tween(RISE_MS)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 16.dp, start = 24.dp, end = 24.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                PillMorph(
                    progress = { progress.value },
                    collapsedDiameter = COLLAPSED_DIAMETER,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(animatedContainer.value)
                        .clickable(enabled = !closing) { close() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedContent(
                            targetState = icon,
                            transitionSpec = {
                                fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                            },
                            label = "TopBannerIcon",
                        ) { currentIcon ->
                            Icon(
                                currentIcon,
                                contentDescription = null,
                                tint = animatedContent.value,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.graphicsLayer {
                                alpha = textAlpha(progress.value)
                            },
                        ) {
                            Spacer(Modifier.width(8.dp))
                            AnimatedContent(
                                targetState = displayedMessage,
                                transitionSpec = {
                                    fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                                        fadeOut(tween(120, easing = FastOutSlowInEasing))
                                },
                                contentAlignment = Alignment.CenterStart,
                                label = "TopBannerText",
                            ) { text ->
                                Text(
                                    text,
                                    color = animatedContent.value,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun holdMillis(text: String): Long =
    (2600L + text.length * 45L).coerceIn(2600L, 7000L)

private fun textAlpha(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    val raw = ((p - TEXT_FADE_START) / (TEXT_FADE_END - TEXT_FADE_START)).coerceIn(0f, 1f)
    return raw * raw * (3f - 2f * raw)
}

@Composable
private fun PillMorph(
    progress: () -> Float,
    collapsedDiameter: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    SubcomposeLayout(modifier) { constraints ->
        val measured = subcompose(PillSlot, content).map {
            it.measure(
                Constraints(
                    minWidth = 0,
                    minHeight = 0,
                    maxWidth = constraints.maxWidth,
                    maxHeight = constraints.maxHeight,
                ),
            )
        }
        val placeable = measured.maxByOrNull { it.width * it.height }
        if (placeable == null) {
            layout(0, 0) {}
        } else {
            val collapsed = collapsedDiameter.roundToPx()
                .coerceAtMost(placeable.height)
                .coerceAtMost(placeable.width)
            val p = progress().coerceIn(0f, 1f)
            val width = (collapsed + (placeable.width - collapsed) * p).roundToInt()
            val height = (collapsed + (placeable.height - collapsed) * p).roundToInt()

            layout(width, height) {
                placeable.place(
                    x = 0,
                    y = ((height - placeable.height) / 2f).roundToInt(),
                )
            }
        }
    }
}

private object PillSlot
