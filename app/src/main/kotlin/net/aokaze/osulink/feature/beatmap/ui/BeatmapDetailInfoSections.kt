/* GNU Affero General Public License v3.0
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.formatAudioDuration
import net.aokaze.osulink.core.util.formatLongDate
import net.aokaze.osulink.core.util.formatNumberGrouped
import net.aokaze.osulink.core.util.formatStat
import net.aokaze.osulink.data.model.BeatmapDto
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.ui.components.StatCell
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun InfoSection(bms: BeatmapsetDto, selectedBeatmapId: Int?) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val map = bms.beatmaps.firstOrNull { it.id == selectedBeatmapId }
        ?: bms.beatmaps.firstOrNull()
    val source = bms.source?.takeIf { it.isNotBlank() }
    val tags = bms.tags?.takeIf { it.isNotBlank() }
    val status = (map?.status ?: bms.status)?.takeIf { it.isNotBlank() }
    val rankedDate = bms.rankedDate?.takeIf { it.isNotBlank() }
    val genre = bms.genre?.name?.takeIf { it.isNotBlank() }
    val language = bms.language?.name?.takeIf { it.isNotBlank() }
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.beatmap_info))

        if (map != null) {
            InfoSubtitle(stringResource(R.string.beatmap_info_stats))
            InfoStatsCard(map, bms.bpm)
            Spacer(Modifier.height(10.dp))
        }

        InfoSubtitle(stringResource(R.string.beatmap_info_metadata))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                source?.let { InfoMetaRow(stringResource(R.string.beatmap_info_source), it) }
                if (genre != null && language != null) {
                    InfoHalfRow(
                        leftLabel = stringResource(R.string.beatmap_info_genre),
                        leftValue = genre,
                        rightLabel = stringResource(R.string.beatmap_info_language),
                        rightValue = language,
                    )
                } else {
                    genre?.let { InfoMetaRow(stringResource(R.string.beatmap_info_genre), it) }
                    language?.let { InfoMetaRow(stringResource(R.string.beatmap_info_language), it) }
                }
                rankedDate?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_ranked),
                        formatLongDate(it, context.resources),
                    )
                }
                tags?.let { value ->
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_tags),
                        value,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(
                                if (expanded) {
                                    R.string.beatmap_info_collapse
                                } else {
                                    R.string.beatmap_info_expand
                                },
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(if (expanded) 180f else 0f),
                        )
                    }
                }
            }
        }

        if (map != null) {
            Spacer(Modifier.height(12.dp))
            InfoSubtitle(stringResource(R.string.beatmap_info_success_rate))
            SuccessRateCard(map)
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun SuccessRateCard(map: BeatmapDto) {
    val colorScheme = MaterialTheme.colorScheme
    val plays = map.playcount ?: 0
    val passes = map.passcount ?: 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            if (plays <= 0) {
                Text(
                    stringResource(R.string.beatmap_info_no_scores),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                )
                return@Column
            }

            val ratio = (passes.toFloat() / plays.toFloat()).coerceIn(0f, 1f)
            val percent = String.format(Locale.US, "%.1f", ratio * 100f)
            Text(
                stringResource(
                    R.string.beatmap_info_success_format,
                    percent,
                    formatNumberGrouped(passes.toLong()),
                    formatNumberGrouped(plays.toLong()),
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colorScheme.surfaceContainerHighest),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colorScheme.primary),
                )
            }
        }
    }
}

@Composable
private fun InfoHalfRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        InfoHalf(leftLabel, leftValue, Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        InfoHalf(rightLabel, rightValue, Modifier.weight(1f))
    }
}

@Composable
private fun InfoHalf(label: String, value: String, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            label,
            fontSize = 11.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InfoSubtitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun InfoStatsCard(map: BeatmapDto, beatmapsetBpm: Double?) {
    val stars = map.difficultyRating.takeIf { it > 0 }?.let {
        "\u2605 " + String.format(Locale.US, "%.2f", it)
    } ?: "-"
    val bpm = (map.bpm ?: beatmapsetBpm)?.let {
        if (it > 1000) "\u221e" else formatStat(it)
    } ?: "-"
    val stats = listOf(
        stringResource(R.string.beatmap_info_stars) to stars,
        stringResource(R.string.beatmap_bpm) to bpm,
        stringResource(R.string.beatmap_length) to formatMapLength(map.totalLength),
        stringResource(R.string.beatmap_info_circles) to formatMapCount(map.countCircles),
        stringResource(R.string.beatmap_info_sliders) to formatMapCount(map.countSliders),
        stringResource(R.string.beatmap_info_spinners) to formatMapCount(map.countSpinners),
        stringResource(R.string.beatmap_info_max_combo) to formatMapCount(map.maxCombo),
        stringResource(R.string.beatmap_info_hit_length) to formatMapLength(map.hitLength),
        stringResource(R.string.beatmap_info_cs) to formatStatValue(map.cs),
        stringResource(R.string.beatmap_info_ar) to formatStatValue(map.ar),
        stringResource(R.string.beatmap_info_od) to formatStatValue(map.od),
        stringResource(R.string.beatmap_info_hp) to formatStatValue(map.hp),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        stats.chunked(3).forEachIndexed { index, row ->
            if (index > 0) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { (label, value) ->
                    StatCell(
                        value = value,
                        label = label,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InfoMetaRow(label: String, value: String, maxLines: Int = 1) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label,
            modifier = Modifier.width(112.dp),
            fontSize = 12.sp,
            color = colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatMapLength(seconds: Int?): String =
    seconds?.let { formatAudioDuration(it, null) } ?: "-"

private fun formatMapCount(value: Int?): String =
    value?.let { formatNumberGrouped(it.toLong()) } ?: "-"

private fun formatStatValue(value: Double?): String =
    value?.let { formatStat(it) } ?: "-"
