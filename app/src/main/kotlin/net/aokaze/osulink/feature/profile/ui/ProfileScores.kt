/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.ui.components.GradeBadge
import net.aokaze.osulink.ui.components.MapCoverImage
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun KudosuCard(user: UserDto) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.profile_kudosu),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${user.kudosu?.total ?: 0}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
internal fun BestScoresCard(
    scores: List<ScoreDto>,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_best_scores))
        Column(modifier = Modifier.fillMaxWidth()) {
            scores.take(10).forEach { score ->
                val bms = score.beatmapset
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { bms?.id?.let(onOpenBeatmapDetail) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MapCoverImage(
                        url = bms?.covers?.list,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            bms?.title ?: stringResource(R.string.common_unknown),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                        )
                        Text(
                            stringResource(R.string.profile_score_stats_format, score.accuracy * 100, score.pp?.toInt() ?: 0),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    GradeBadge(rank = score.rank ?: "?", height = 24.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun MostPlayedCard(
    items: List<MostPlayedBeatmapDto>,
    onOpenBeatmapDetail: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_most_played))
        Column(modifier = Modifier.fillMaxWidth()) {
            items.take(10).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.beatmapset?.id?.let(onOpenBeatmapDetail) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MapCoverImage(
                        url = item.beatmapset?.covers?.list,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.beatmapset?.title ?: stringResource(R.string.common_unknown),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                        )
                        Text(
                            stringResource(R.string.profile_plays_count, item.count),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
