/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

val SkillAxisRainbowColors: List<Color> = listOf(
    Color(0xFFF44336),
    Color(0xFFFF9800),
    Color(0xFFFFC107),
    Color(0xFF4CAF50),
    Color(0xFF2196F3),
    Color(0xFF9C27B0),
)

@Composable
fun SkillRadar(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    axisColors: List<Color> = SkillAxisRainbowColors,
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    Canvas(modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = min(size.width, size.height) / 2f
        val r = maxR * 0.70f

        for (ring in 1..4) {
            val rr = r * ring / 4f
            val ringPath = Path()
            for (i in 0..6) {
                val (x, y) = radarVertex(cx, cy, rr, i)
                if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
            }
            ringPath.close()
            drawPath(
                ringPath,
                color = scheme.outlineVariant.copy(alpha = 0.6f),
                style = Stroke(width = 1f),
            )
        }

        for (i in 0 until 6) {
            val (x, y) = radarVertex(cx, cy, r, i)
            drawLine(
                color = scheme.outlineVariant.copy(alpha = 0.5f),
                start = Offset(cx, cy),
                end = Offset(x, y),
                strokeWidth = 1f,
            )
        }

        val radiusFor = { i: Int ->
            r * (values[i % 6].coerceIn(0f, 100f) / 100f)
        }
        for (i in 0 until 6) {
            val (x1, y1) = radarVertex(cx, cy, radiusFor(i), i)
            val (x2, y2) = radarVertex(cx, cy, radiusFor(i + 1), i + 1)
            val color = axisColors[i % axisColors.size]
            val wedge = Path().apply {
                moveTo(cx, cy)
                lineTo(x1, y1)
                lineTo(x2, y2)
                close()
            }
            drawPath(wedge, color = color.copy(alpha = 0.30f))
        }

        for (i in 0 until 6) {
            val (x1, y1) = radarVertex(cx, cy, radiusFor(i), i)
            val (x2, y2) = radarVertex(cx, cy, radiusFor(i + 1), i + 1)
            drawLine(
                color = axisColors[i % axisColors.size].copy(alpha = 0.95f),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 2f,
            )
        }

        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = scheme.onSurfaceVariant.toArgb()
            textSize = 9.sp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        labels.forEachIndexed { i, label ->
            val (x, y) = radarVertex(cx, cy, r * 1.2f, i)
            drawContext.canvas.nativeCanvas.drawText(label, x, y + paint.textSize / 3f, paint)
        }
    }
}

private fun radarVertex(cx: Float, cy: Float, radius: Float, i: Int): Pair<Float, Float> {
    val angle = (-120f + i * 60f) / 180f * PI.toFloat()
    return Pair(cx + cos(angle) * radius, cy + sin(angle) * radius)
}
