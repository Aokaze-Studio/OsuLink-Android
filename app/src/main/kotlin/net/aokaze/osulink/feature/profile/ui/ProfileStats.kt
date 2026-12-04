/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.formatDuration
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun RankHistoryCard(history: List<Int>) {
    val colorScheme = MaterialTheme.colorScheme
    val ranks = history.map { it.toFloat() }
    val maxY = (ranks.maxOrNull() ?: 0f) + 50f
    val minY = ((ranks.minOrNull() ?: 0f) - 50f).coerceAtLeast(0f)

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.profile_rank_history),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "#${history.lastOrNull() ?: 0}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
            )
        }
        LineChart(
            values = ranks,
            minY = minY,
            maxY = maxY,
            color = colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(110.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun LineChart(
    values: List<Float>,
    minY: Float,
    maxY: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val range = (maxY - minY).coerceAtLeast(1f)

        for (i in 0..4) {
            val y = h - (h * i / 4f)
            drawLine(
                color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f,
            )
        }

        if (values.isEmpty()) return@Canvas

        val step = w / (values.size - 1).coerceAtLeast(1)
        val path = Path()
        values.forEachIndexed { index, v ->
            val x = index * step
            val y = ((v - minY) / range) * h
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        val area = Path().apply {
            addPath(path)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(area, color.copy(alpha = 0.1f))

        drawPath(
            path,
            color = color,
            style = Stroke(width = 2.5f),
        )
    }
}

@Composable
internal fun ProfileProgressCard(stats: net.aokaze.osulink.data.model.UserStatisticsDto) {
    val colorScheme = MaterialTheme.colorScheme
    val level = stats.levelCurrent
    val progress = (stats.levelProgress * 100).toInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_progress))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.profile_lvl) + " $level",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "$progress%",
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { stats.levelProgress.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = OsuColors.amber,
                trackColor = colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(14.dp))
            Row {
                ProfileProgressStat(
                    icon = Icons.Rounded.Timer,
                    label = stringResource(R.string.profile_play_time),
                    value = formatDuration(stats.playTime),
                    color = OsuColors.blue,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                ProfileProgressStat(
                    icon = Icons.Rounded.PlayArrow,
                    label = stringResource(R.string.profile_play_count),
                    value = formatNumber(stats.playCount.toLong()),
                    color = OsuColors.purple,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun ProfileProgressStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
