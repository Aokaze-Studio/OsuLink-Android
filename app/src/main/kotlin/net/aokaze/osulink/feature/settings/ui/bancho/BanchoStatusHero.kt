/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui.bancho

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import net.aokaze.osulink.R
import net.aokaze.osulink.data.repository.BanchoStatus

@Composable
internal fun StatusHero(
    status: BanchoStatus,
    metrics: BanchoMetrics,
    animationsEnabled: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val severity = overallSeverity(status)
    val accent = severity.color(colorScheme)
    val title = stringResource(
        when (severity) {
            Severity.NORMAL -> R.string.bancho_status_all_ok
            Severity.DEGRADED -> R.string.bancho_status_degraded
            Severity.OUTAGE -> R.string.bancho_status_outage
            Severity.UNKNOWN -> R.string.bancho_status_unknown
        },
    )
    val subtitle = stringResource(
        when (severity) {
            Severity.NORMAL -> R.string.bancho_status_all_ok_desc
            Severity.DEGRADED -> R.string.bancho_status_degraded_desc
            Severity.OUTAGE -> R.string.bancho_status_outage_desc
            Severity.UNKNOWN -> R.string.bancho_status_unknown_desc
        },
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HexagonWaveBadge(
                accent = accent,
                animationsEnabled = animationsEnabled,
                modifier = Modifier.size(84.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    TinyStatusPill(
                        text = stringResource(
                            R.string.bancho_status_avg_format,
                            formatAvailability(metrics.average),
                        ),
                        color = accent,
                    )
                    TinyStatusPill(
                        text = stringResource(
                            R.string.bancho_status_services_count,
                            metrics.operational,
                            metrics.totalServices,
                        ),
                        color = colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
internal fun TinyStatusPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.13f),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
internal fun HexagonWaveBadge(
    accent: Color,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "banchoHexWave")
    val animatedPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "banchoHexWavePhase",
    )
    val phase = if (animationsEnabled) animatedPhase else 0.28f

    Canvas(modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f * 0.94f
        val hex = Path()
        for (index in 0..5) {
            val angle = (-90.0 + index * 60.0) * PI / 180.0
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (index == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
        }
        hex.close()

        drawPath(hex, color = accent.copy(alpha = 0.11f))
        clipPath(hex) {
            repeat(3) { index ->
                val wave = Path()
                val amplitude = size.height * 0.045f
                val baseY = size.height * (0.40f + index * 0.12f)
                var x = -size.width * 0.15f
                wave.moveTo(x, baseY)
                while (x <= size.width * 1.15f) {
                    val y = baseY + sin(
                        (x / size.width * PI * 2.2 + phase * PI * 2.0 + index * 0.8),
                    ).toFloat() * amplitude
                    wave.lineTo(x, y)
                    x += size.width / 34f
                }
                drawPath(
                    path = wave,
                    color = accent.copy(alpha = 0.28f + index * 0.16f),
                    style = Stroke(
                        width = size.minDimension * 0.018f,
                        cap = StrokeCap.Round,
                    ),
                )
            }
        }
        drawPath(
            path = hex,
            color = accent.copy(alpha = 0.9f),
            style = Stroke(width = size.minDimension * 0.018f),
        )
    }
}
