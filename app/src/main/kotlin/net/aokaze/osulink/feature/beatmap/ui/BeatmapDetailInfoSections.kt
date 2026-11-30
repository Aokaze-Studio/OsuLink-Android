/* MIT License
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
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.surfaceVariant.copy(alpha = 0.16f),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                map?.version?.takeIf { it.isNotBlank() }?.let { version ->
                    InfoMetaRow(stringResource(R.string.beatmap_info_difficulty), version)
                }
                status?.let { InfoMetaRow(stringResource(R.string.beatmap_info_status), it.uppercase()) }
                genre?.let { InfoMetaRow(stringResource(R.string.beatmap_info_genre), it) }
                language?.let { InfoMetaRow(stringResource(R.string.beatmap_info_language), it) }
                rankedDate?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_ranked),
                        formatLongDate(it, context.resources),
                    )
                }
                source?.let { InfoMetaRow(stringResource(R.string.beatmap_info_source), it) }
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
                bms.video?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_video),
                        stringResource(
                            if (it) R.string.beatmap_info_yes else R.string.beatmap_info_no,
                        ),
                    )
                }
                bms.nsfw?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_nsfw),
                        stringResource(
                            if (it) R.string.beatmap_info_yes else R.string.beatmap_info_no,
                        ),
                    )
                }
                bms.offset?.takeIf { it != 0 }?.let {
                    InfoMetaRow(stringResource(R.string.beatmap_info_offset), "$it ms")
                }
                map?.playcount?.takeIf { it > 0 }?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_playcount),
                        formatNumberGrouped(it),
                    )
                }
                map?.passcount?.takeIf { it > 0 }?.let {
                    InfoMetaRow(
                        stringResource(R.string.beatmap_info_passcount),
                        formatNumberGrouped(it),
                    )
                }
                map?.id?.let {
                    InfoMetaRow(stringResource(R.string.beatmap_info_beatmap_id), it.toString())
                }
                InfoMetaRow(
                    stringResource(R.string.beatmap_info_beatmapset_id),
                    bms.id.toString(),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.16f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
            stats.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { (label, value) ->
                        InfoStatCell(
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
}

@Composable
private fun InfoStatCell(value: String, label: String, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            label,
            fontSize = 10.sp,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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

@Composable
internal fun CreatorSection(
    bms: BeatmapsetDto,
    creatorAvatarUrl: String?,
    onOpenProfile: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.beatmap_creator))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { (bms.creatorId ?: bms.userId)?.let(onOpenProfile) }
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = creatorAvatarUrl,
                    contentDescription = bms.creator,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                bms.creator ?: stringResource(R.string.common_unknown),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}
