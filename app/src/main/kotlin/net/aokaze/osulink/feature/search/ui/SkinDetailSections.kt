/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.parseHexColor
import net.aokaze.osulink.data.model.SkinDetail
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@OptIn(ExperimentalLayoutApi::class)

@Composable
internal fun SkinHero(imageUrl: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
internal fun SkinStats(detail: SkinDetail) {
    val usesLabel = stringResource(R.string.skin_detail_uses)
    val sizeLabel = stringResource(R.string.skin_detail_size)
    val filesLabel = stringResource(R.string.skin_detail_files)
    val iniLabel = stringResource(R.string.skin_detail_ini)
    val hostLabel = stringResource(R.string.skin_detail_download_host)
    val checkedLabel = stringResource(R.string.skin_detail_checked)
    val rows = listOfNotNull(
        detail.uses?.let { usesLabel to formatUses(it) },
        detail.downloadSize?.let { sizeLabel to it },
        detail.fileCount?.let { filesLabel to it },
        detail.iniVersion?.let { iniLabel to it },
        detail.downloadHost?.let { hostLabel to it },
        detail.linkChecked?.let { checkedLabel to it },
    ).chunked(2)

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (label, value) ->
                    StatCell(
                        label = label,
                        value = value,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun SkinInfoSection(detail: SkinDetail) {
    val colorScheme = MaterialTheme.colorScheme
    val description = detail.description?.takeIf { it.isNotBlank() }
    val forumTitle = detail.forumTitle?.takeIf { it.isNotBlank() }
    val colors = remember(detail.comboColors) {
        detail.comboColors.mapNotNull(::parseHexColor)
    }
    if (description == null && forumTitle == null && colors.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.skin_detail_info))
        description?.let { text ->
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
        }
        forumTitle?.let { title ->
            Text(
                text = stringResource(R.string.skin_detail_forum, title),
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant,
            )
        }
        if (colors.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.skin_detail_colors),
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                colors.take(10).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SkinTags(detail: SkinDetail) {
    val tags = remember(detail) {
        buildList {
            detail.modes.forEach { add(it) }
            if (detail.hasHdAssets) add("HD @2x")
            if (detail.hasHitsounds) add("Hitsounds")
            if (detail.hasCustomCursor) add("Cursor")
            if (detail.hasCursorTrail) add("Cursor trail")
        }
    }

    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tags.forEach { tag ->
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = tag,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

private fun formatUses(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fm", value / 1_000_000.0)
    value >= 1_000 -> String.format(Locale.getDefault(), "%.1fk", value / 1_000.0)
    else -> value.toString()
}
