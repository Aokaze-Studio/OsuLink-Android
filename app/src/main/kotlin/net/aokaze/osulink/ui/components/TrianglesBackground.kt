/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) — Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import net.aokaze.osulink.ui.components.anim.rememberScreenAnimationsEnabled

@Composable
fun Modifier.trianglesLine(
    color: Color = Color.White,
    alpha: Float = 0.45f,
    scaleAdjust: Float = 0.4f,
    velocity: Float = 0.8f,
    spawnRatio: Float = 2f,
    strokeWidth: Dp = 0.8.dp,
    depth: Float = 1f,
    fixedSizePx: Float? = null,
): Modifier {
    val particles = remember(scaleAdjust, color, depth) {
        val rng = Random(SEED)
        Array(MAX_PARTICLES) {
            val d = rng.nextFloat()
            val far = d * d
            val sizeF = lerp(1f, lerp(0.45f, 1.15f, far), depth)
            val bright = lerp(1f, lerp(0.35f, 1f, far), depth)
            val rgbF = lerp(1f, 0.82f, depth * far)
            TriangleParticle(
                x = rng.nextFloat(),
                speed = normalSpeed(rng),
                phase = rng.nextFloat(),
                sizeF = sizeF,
                bright = bright,
                color = Color(
                    red = (color.red * rgbF).coerceIn(0f, 1f),
                    green = (color.green * rgbF).coerceIn(0f, 1f),
                    blue = (color.blue * rgbF).coerceIn(0f, 1f),
                ),
            )
        }
    }
    val paths = remember { Array(MAX_PARTICLES) { Path() } }

    val animationsEnabled = rememberScreenAnimationsEnabled()
    val progress: State<Float> = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "trianglesTime")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = TIME_CYCLE_MS, easing = LinearEasing),
            ),
            label = "trianglesProgress",
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    return drawWithCache {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
        onDrawBehind {
            drawTrianglesLine(
                timeMs = progress.value * TIME_CYCLE_MS,
                particles = particles,
                paths = paths,
                alpha = alpha,
                stroke = stroke,
                scaleAdjust = scaleAdjust,
                velocity = velocity,
                spawnRatio = spawnRatio,
                fixedSizePx = fixedSizePx,
            )
        }
    }
}

@Composable
fun TrianglesLine(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    alpha: Float = 0.45f,
    scaleAdjust: Float = 0.4f,
    velocity: Float = 0.8f,
    spawnRatio: Float = 2f,
    strokeWidth: Dp = 0.8.dp,
    depth: Float = 1f,
    fixedSizePx: Float? = null,
) {
    Spacer(
        modifier.trianglesLine(
            color = color,
            alpha = alpha,
            scaleAdjust = scaleAdjust,
            velocity = velocity,
            spawnRatio = spawnRatio,
            strokeWidth = strokeWidth,
            depth = depth,
            fixedSizePx = fixedSizePx,
        ),
    )
}

private fun DrawScope.drawTrianglesLine(
    timeMs: Float,
    particles: Array<TriangleParticle>,
    paths: Array<Path>,
    alpha: Float,
    stroke: Stroke,
    scaleAdjust: Float,
    velocity: Float,
    spawnRatio: Float,
    fixedSizePx: Float? = null,
) {
    if (size.width <= 0f || size.height <= 0f) return

    val unit = max(size.height, 1f) / 60f

    val baseTriW = fixedSizePx ?: max(100f * scaleAdjust * unit, 12.dp.toPx())
    val baseTriH = baseTriW * 0.866f
    val relH = baseTriH / size.height
    val rate = if (fixedSizePx != null) velocity * 50f / size.height else velocity * 50f / 60f
    val wrap = 1f + relH

    val count = max(
        1,
        (size.width / (baseTriW * 2.5f) * spawnRatio).toInt(),
    ).coerceAtMost(MAX_PARTICLES)

    for (i in 0 until count) {
        val p = particles[i]
        val travel = (timeMs / 1000f) * rate * max(0.5f, p.speed) + p.phase
        val y = (1f - (travel % wrap)) * size.height
        val x = p.x * size.width

        val triW = baseTriW * p.sizeF
        val triH = baseTriH * p.sizeF

        val fade = min(
            (size.height - y) / triH,
            (y + triH) / triH,
        ).coerceIn(0f, 1f)

        val path = paths[i]
        path.rewind()
        path.moveTo(x, y)
        path.lineTo(x + triW / 2f, y + triH)
        path.lineTo(x - triW / 2f, y + triH)
        path.close()
        drawPath(path, p.color, alpha = alpha * fade * p.bright, style = stroke)
    }
}

private data class TriangleParticle(
    val x: Float,
    val speed: Float,
    val phase: Float,
    val sizeF: Float,
    val bright: Float,
    val color: Color,
)

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun normalSpeed(rng: Random): Float {
    val u1 = 1f - rng.nextFloat()
    val u2 = 1f - rng.nextFloat()
    val randStdNormal = sqrt(-2.0 * ln(u1.toDouble())) * sin(2.0 * PI * u2)
    return max(0.1f, (0.5f + 0.16f * randStdNormal.toFloat()))
}

private const val SEED = 64140L
private const val MAX_PARTICLES = 64
private const val TIME_CYCLE_MS = 120_000
