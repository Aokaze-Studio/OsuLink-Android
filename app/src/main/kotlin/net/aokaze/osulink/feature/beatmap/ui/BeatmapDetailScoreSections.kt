/* GNU Affero General Public License v3.0
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.ui.components.GradeBadge
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

internal data class LeaderboardEntry(
    val score: ScoreDto,
    val rankLabel: String,
    val highlight: Boolean,
    val dividerAbove: Boolean = false,
)

internal fun buildLeaderboardEntries(
    scores: List<ScoreDto>,
    myScore: ScoreDto?,
    myScorePosition: Int?,
    currentUserId: Int?,
): List<LeaderboardEntry> {
    val rank1 = scores.firstOrNull()
    val pinned = buildList {
        if (myScore != null) add(myScore)
        if (rank1 != null && myScore?.userId != rank1.userId) add(rank1)
    }
    val pinnedIds = pinned.mapNotNull { it.userId }.toSet()
    val youBoardIndex = scores.indexOfFirst { it.userId != null && it.userId == currentUserId }
    val youRank = myScorePosition ?: youBoardIndex.takeIf { it >= 0 }?.plus(1)

    val entries = ArrayList<LeaderboardEntry>(pinned.size + minOf(scores.size, 50))
    pinned.forEach { score ->
        val isYou = score.userId == currentUserId
        entries += LeaderboardEntry(
            score = score,
            rankLabel = when {
                !isYou -> "#1"
                youRank != null -> "#$youRank"
                else -> "#?"
            },
            highlight = isYou,
        )
    }
    var dividerPending = entries.isNotEmpty()
    scores.take(50).forEachIndexed { index, score ->
        if (score.userId in pinnedIds) return@forEachIndexed
        entries += LeaderboardEntry(
            score = score,
            rankLabel = "#${index + 1}",
            highlight = false,
            dividerAbove = dividerPending,
        )
        dividerPending = false
    }
    return entries
}

@Composable
internal fun LeaderboardHeader(
    loading: Boolean,
    empty: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.beatmap_leaderboard))
        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OsuSpinner(size = 24.dp)
                }
            }
            empty -> {
                Text(
                    stringResource(R.string.beatmap_no_scores),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
internal fun LeaderboardRowItem(
    entry: LeaderboardEntry,
    isLast: Boolean,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (entry.dividerAbove) {
            SectionDivider()
        }
        ScoreRow(
            score = entry.score,
            rankLabel = entry.rankLabel,
            highlight = entry.highlight,
            onOpenProfile = onOpenProfile,
        )
        if (isLast) {
            SectionDivider()
        }
    }
}

@Composable
private fun ScoreRow(
    score: ScoreDto,
    rankLabel: String,
    highlight: Boolean,
    onOpenProfile: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    val rankDigits = rankLabel.count { it.isDigit() }
    val rankFontSize = when {
        rankDigits <= 3 -> 11.sp
        rankDigits == 4 -> 10.sp
        rankDigits == 5 -> 9.sp
        else -> 8.sp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (highlight) colorScheme.primaryContainer.copy(alpha = 0.30f) else Color.Transparent,
            )
            .clickable(onClick = onOpenProfile)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            rankLabel,
            fontWeight = FontWeight.Bold,
            fontSize = rankFontSize,
            color = colorScheme.primary,
            maxLines = 1,
            modifier = Modifier
                .widthIn(min = 26.dp)
                .padding(end = 4.dp),
        )
        AsyncImage(
            model = score.user?.avatarUrl,
            contentDescription = score.user?.username,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                score.user?.username ?: stringResource(R.string.common_unknown),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
            Text(
                stringResource(
                    R.string.beatmap_score_stats_format,
                    formatNumber(if (score.totalScore > 0) score.totalScore else score.score),
                    score.accuracy * 100,
                    score.maxCombo,
                ),
                fontSize = 10.sp,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        GradeBadge(rank = score.rank ?: "?", height = 20.dp)
    }
}
