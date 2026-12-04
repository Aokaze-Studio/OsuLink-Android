/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui.bancho

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.ui.components.OsuProgressRing

@Composable
internal fun MetricCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainer,
        modifier = modifier.height(116.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
        ) {
            Text(
                text = title,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
internal fun TrafficCard(metrics: BanchoMetrics, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    MetricCard(stringResource(R.string.bancho_status_total_online), modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatCount(metrics.totalOnline),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.bancho_status_players_suffix),
                modifier = Modifier.padding(bottom = 3.dp),
                fontSize = 9.sp,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        SplitBar(
            share = metrics.stableShare,
            startColor = colorScheme.primary,
            endColor = colorScheme.secondary,
        )
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth()) {
            LegendItem(
                color = colorScheme.primary,
                text = "${stringResource(R.string.bancho_status_stable)} ${formatCount(metrics.stableOnline)}",
                modifier = Modifier.weight(1f),
            )
            LegendItem(
                color = colorScheme.secondary,
                text = "${stringResource(R.string.bancho_status_lazer)} ${formatCount(metrics.lazerOnline)}",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun RoomsCard(metrics: BanchoMetrics, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    MetricCard(stringResource(R.string.bancho_status_total_rooms), modifier) {
        Text(
            text = formatCount(metrics.totalRooms),
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoomBar(
                label = stringResource(R.string.bancho_status_stable),
                count = metrics.stableRooms,
                share = metrics.stableRoomShare,
                color = colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            RoomBar(
                label = stringResource(R.string.bancho_status_lazer),
                count = metrics.lazerRooms,
                share = metrics.lazerRoomShare,
                color = colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                R.string.bancho_status_per_room,
                metrics.perRoom?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "—",
            ),
            fontSize = 9.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun RoomBar(
    label: String,
    count: Int?,
    share: Float?,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((share ?: 0f).coerceIn(0f, 1f).coerceAtLeast(0.03f))
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color.copy(alpha = 0.7f)),
            )
        }
        Spacer(Modifier.height(3.dp))
        Row(Modifier.fillMaxWidth()) {
            Text(label, fontSize = 8.sp, color = colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.weight(1f))
            Text(
                formatCount(count),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun AvailabilityCard(metrics: BanchoMetrics, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    MetricCard(stringResource(R.string.bancho_status_availability), modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatAvailability(metrics.average),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.bancho_status_average),
                modifier = Modifier.padding(bottom = 3.dp),
                fontSize = 9.sp,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(7.dp))
        RangeScale(
            minimum = metrics.minimum,
            maximum = metrics.maximum,
            average = metrics.average,
            color = colorScheme.primary,
            modifier = Modifier.fillMaxWidth().height(9.dp),
        )
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = "${stringResource(R.string.bancho_status_min)} ${formatAvailability(metrics.minimum)}",
                fontSize = 8.sp,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${stringResource(R.string.bancho_status_max)} ${formatAvailability(metrics.maximum)}",
                fontSize = 8.sp,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun RangeScale(
    minimum: Double?,
    maximum: Double?,
    average: Double?,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(modifier) {
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(color = track, cornerRadius = radius)
        if (minimum != null && maximum != null) {
            val left = (minimum / 100.0 * size.width).toFloat().coerceIn(0f, size.width)
            val right = (maximum / 100.0 * size.width).toFloat().coerceIn(0f, size.width)
            if (right > left) {
                drawRoundRect(
                    color = color.copy(alpha = 0.55f),
                    topLeft = Offset(left, 0f),
                    size = Size(right - left, size.height),
                    cornerRadius = radius,
                )
            }
        }
        average?.let {
            drawCircle(
                color = color,
                radius = 3.5.dp.toPx(),
                center = Offset((it / 100.0 * size.width).toFloat(), size.height / 2f),
            )
        }
    }
}

@Composable
internal fun CoverageCard(metrics: BanchoMetrics, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    MetricCard(stringResource(R.string.bancho_status_coverage), modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                OsuProgressRing(
                    progress = metrics.coverage,
                    modifier = Modifier.fillMaxSize(),
                    color = colorScheme.primary,
                    trackColor = colorScheme.surfaceContainerHighest,
                    strokeWidth = 4.dp,
                )
                Text(
                    text = "${metrics.knownServices}/${metrics.totalServices}",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                LegendItem(colorScheme.primary, stringResource(R.string.bancho_status_operational), metrics.operational)
                LegendItem(OsuColors.amber, stringResource(R.string.bancho_status_degraded_short), metrics.degraded)
                LegendItem(colorScheme.error, stringResource(R.string.bancho_status_outage_short), metrics.outage)
                LegendItem(colorScheme.onSurfaceVariant, stringResource(R.string.bancho_status_unknown_short), metrics.unknown)
            }
        }
    }
}

@Composable
internal fun LegendItem(color: Color, text: String, count: Int? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.weight(1f))
        if (count != null) {
            Text(
                text = count.toString(),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun SplitBar(
    share: Float?,
    startColor: Color,
    endColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        if (share != null) {
            val start = share.coerceIn(0f, 1f)
            Box(
                Modifier
                    .weight(start.coerceAtLeast(0.02f))
                    .fillMaxSize()
                    .background(startColor),
            )
            Box(
                Modifier
                    .weight((1f - start).coerceAtLeast(0.02f))
                    .fillMaxSize()
                    .background(endColor),
            )
        }
    }
}
