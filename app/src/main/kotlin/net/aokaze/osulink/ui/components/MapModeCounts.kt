/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.core.util.GameModes

@Composable
fun MapModeCounts(
    counts: Map<String, Int>,
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp,
    fontSize: TextUnit = 9.sp,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    if (counts.isEmpty()) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GameModes.ALL.forEach { mode ->
            val count = counts[mode.key] ?: return@forEach
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(mode.iconRes),
                    contentDescription = mode.label,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize),
                )
                Text(
                    "$count",
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.15f,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                )
            }
        }
    }
}
