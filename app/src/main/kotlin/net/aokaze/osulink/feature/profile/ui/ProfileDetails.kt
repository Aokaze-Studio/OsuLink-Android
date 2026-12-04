/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Score
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tablet
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.core.util.parseHexColor
import net.aokaze.osulink.data.model.BadgeDto
import net.aokaze.osulink.data.model.GradeCountsDto
import net.aokaze.osulink.data.model.UserGroupDto
import net.aokaze.osulink.ui.components.BadgeDetailDialog
import net.aokaze.osulink.ui.components.BadgeImage
import net.aokaze.osulink.ui.components.GradeChip
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun DetailedStatsCard(
    stats: net.aokaze.osulink.data.model.UserStatisticsDto,
) {
    val colorScheme = MaterialTheme.colorScheme
    val items = listOf(
        Triple(stringResource(R.string.profile_total_hits), "${stats.totalHits}", Icons.Rounded.TouchApp),
        Triple(stringResource(R.string.profile_max_combo), "${stats.maximumCombo}x", Icons.Rounded.Link),
        Triple(stringResource(R.string.profile_total_score), formatNumber(stats.totalScore), Icons.Rounded.Score),
        Triple(stringResource(R.string.profile_ranked_score), formatNumber(stats.rankedScore), Icons.Rounded.WorkspacePremium),
        Triple(
            stringResource(R.string.profile_country_rank),
            "#${stats.countryRank ?: stringResource(R.string.common_not_available)}",
            Icons.Rounded.Flag,
        ),
        Triple(
            stringResource(R.string.profile_global_rank),
            "#${stats.globalRank ?: stringResource(R.string.common_not_available)}",
            Icons.Rounded.Public,
        ),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_detailed_stats))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            items.forEach { (label, value, icon) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(label, color = colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun GradeCountsCard(grades: GradeCountsDto) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.dashboard_grade_title))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GradeChip("SSH", grades.ssh, Modifier.weight(1f))
            GradeChip("SS", grades.ss, Modifier.weight(1f))
            GradeChip("SH", grades.sh, Modifier.weight(1f))
            GradeChip("S", grades.s, Modifier.weight(1f))
            GradeChip("A", grades.a, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileBadgesStrip(badges: List<BadgeDto>) {
    if (badges.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            badges.forEach { badge ->
                var showDetail by remember(badge) { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDetail = true },
                    contentAlignment = Alignment.Center,
                ) {
                    BadgeImage(badge = badge, size = 40.dp)
                }
                if (showDetail) {
                    BadgeDetailDialog(badge = badge, onDismiss = { showDetail = false })
                }
            }
        }
        SectionDivider()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GroupsCard(groups: List<UserGroupDto>) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_groups))
        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            groups.forEach { group ->
                val color = parseHexColor(group.colour) ?: colorScheme.primary
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(color.copy(alpha = 0.15f))
                        .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        group.shortName?.takeIf { it.isNotEmpty() } ?: group.name ?: "",
                        color = color,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlaystyleCard(playstyles: List<String>) {
    val color = osuPink(LocalContext.current)
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.profile_playstyle))
        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            playstyles.forEach { style ->
                val (label, icon) = playstyleInfo(style)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(color.copy(alpha = 0.15f))
                        .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            label,
                            color = color,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

internal fun playstyleInfo(style: String): Pair<String, androidx.compose.ui.graphics.vector.ImageVector> =
    when (style.lowercase()) {
        "mouse" -> "Mouse" to Icons.Rounded.Mouse
        "tablet" -> "Tablet" to Icons.Rounded.Tablet
        "keyboard" -> "Keyboard" to Icons.Rounded.Keyboard
        "touch" -> "Touch" to Icons.Rounded.TouchApp
        else -> style.replaceFirstChar { it.uppercase() } to Icons.Rounded.SportsEsports
    }
