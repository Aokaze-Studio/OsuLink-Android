/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.accuracyPercent
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.data.model.UserStatisticsDto

@Composable
internal fun MiniStatsGrid(stats: net.aokaze.osulink.data.model.UserStatisticsDto) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MiniStat(
            label = stringResource(R.string.profile_pp),
            value = "${stats.pp.toInt()}",
            modifier = Modifier.weight(1f),
        )
        MiniStat(
            label = stringResource(R.string.profile_acc),
            value = String.format("%.2f", accuracyPercent(stats.accuracy)),
            modifier = Modifier.weight(1f),
        )
        MiniStat(
            label = stringResource(R.string.profile_ranked),
            value = formatNumber(stats.rankedScore),
            modifier = Modifier.weight(1f),
        )
        MiniStat(
            label = stringResource(R.string.profile_lvl),
            value = "${stats.levelCurrent}",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
