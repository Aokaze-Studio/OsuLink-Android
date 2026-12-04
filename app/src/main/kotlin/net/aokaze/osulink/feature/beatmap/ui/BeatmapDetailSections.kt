/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import net.aokaze.osulink.R
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.formatDuration
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.ui.components.StatCell
import net.aokaze.osulink.ui.components.preview.PreviewHero
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun DetailCover(
    bms: BeatmapsetDto,
    creatorAvatarUrl: String?,
    onOpenProfile: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    val coverUrl = bms.covers?.cover2x
        ?: bms.covers?.cover
        ?: Links.beatmapCover(bms.id)

    PreviewHero(
        imageUrl = coverUrl,
        gradientTopAlpha = 0.10f,
        gradientBottomAlpha = 0.90f,
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            StatusBadge(bms.status)
            Spacer(Modifier.height(6.dp))
            Text(
                bms.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                ),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(R.string.beatmap_artist_by, bms.artist),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { (bms.creatorId ?: bms.userId)?.let(onOpenProfile) }
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = creatorAvatarUrl,
                        contentDescription = bms.creator,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(
                        R.string.beatmap_mapped_by,
                        bms.creator ?: stringResource(R.string.common_unknown),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = colorScheme.onSurface.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
internal fun StatusBadge(status: String?) {
    val (bg, fg) = OsuColors.statusColor(status)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            status?.uppercase() ?: stringResource(R.string.beatmap_status_unknown),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
        )
    }
}

@Composable
internal fun DetailStatsRow(bms: BeatmapsetDto, selectedBeatmapId: Int?) {
    val colorScheme = MaterialTheme.colorScheme
    val divider = colorScheme.outlineVariant.copy(alpha = 0.4f)
    val selectedMap = bms.beatmaps.firstOrNull { it.id == selectedBeatmapId }
        ?: bms.beatmaps.firstOrNull()
    val length = selectedMap?.totalLength

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatCell(
            value = bms.bpm?.toInt()?.toString() ?: "-",
            label = stringResource(R.string.beatmap_bpm),
            modifier = Modifier.weight(1f),
        )
        StatDivider(divider)
        StatCell(
            value = length?.let { formatDuration(it) } ?: "-",
            label = stringResource(R.string.beatmap_length),
            modifier = Modifier.weight(1f),
        )
        StatDivider(divider)
        StatCell(
            value = formatNumber((bms.playCount ?: 0).toLong()),
            label = stringResource(R.string.beatmap_plays),
            modifier = Modifier.weight(1f),
        )
        StatDivider(divider)
        StatCell(
            value = formatNumber((bms.favouriteCount ?: 0).toLong()),
            label = stringResource(R.string.beatmap_fav),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatDivider(color: Color) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(22.dp)
            .background(color),
    )
}
