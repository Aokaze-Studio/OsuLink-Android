/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.rankings.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.R
import net.aokaze.osulink.feature.rankings.RankingRow
import net.aokaze.osulink.feature.rankings.RankingsViewModel
import net.aokaze.osulink.ui.components.CountryFlagImage
import net.aokaze.osulink.ui.components.DropdownSectionHeader
import net.aokaze.osulink.ui.components.SelectionChip
import net.aokaze.osulink.ui.components.SelectionDropdown
import net.aokaze.osulink.ui.components.preloadCountryFlags
import net.aokaze.osulink.ui.components.rememberAvatarPlaceholderPainter
import net.aokaze.osulink.ui.components.trianglesLine

@Composable
internal fun CountryFilter(
    selected: String?,
    onSelect: (String?) -> Unit,
    onClear: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val names = rememberCountryNames()
    var dropdownOpen by remember { mutableStateOf(false) }

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(PaddingValues(start = 12.dp, top = 2.dp, end = 12.dp, bottom = 10.dp)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            SelectionChip(
                label = selected?.let { countryName(it, names) }
                    ?: stringResource(R.string.rankings_country_all),
                isActive = selected != null,
                onClick = { dropdownOpen = !dropdownOpen },
                leading = {
                    if (selected != null) {
                        CountryFlagImage(countryCode = selected, size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                },
                trailing = {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        if (dropdownOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            if (selected != null) {
                Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.errorContainer.copy(alpha = 0.6f))
                        .clickable(onClick = onClear),
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .trianglesLine(
                                scaleAdjust = 0.3f,
                                velocity = 0.6f,
                                spawnRatio = 2f,
                                alpha = 0.5f,
                            ),
                    )
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            tint = colorScheme.onErrorContainer,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            stringResource(R.string.rankings_clear),
                            fontSize = 11.sp,
                            color = colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }

    if (dropdownOpen) {
        CountryDropdown(
            selected = selected,
            onSelect = { code ->
                dropdownOpen = false
                if (code != selected) onSelect(code)
            },
            onDismiss = { dropdownOpen = false },
        )
    }
}

private object CountryNameCache {
    @Volatile private var localeTag: String? = null
    @Volatile private var names: Map<String, String> = emptyMap()

    fun get(context: Context): Map<String, String> {
        val tag = context.resources.configuration.locales[0]?.toLanguageTag().orEmpty()
        if (tag == localeTag) return names
        synchronized(this) {
            if (tag == localeTag) return names
            val built = HashMap<String, String>(RankingsViewModel.countryCodes.size)
            for (code in RankingsViewModel.countryCodes) {
                val id = context.resources.getIdentifier(
                    "country_${code.lowercase()}", "string", context.packageName,
                )
                built[code] = if (id != 0) context.getString(id) else code
            }
            names = built
            localeTag = tag
            return built
        }
    }
}

@Composable
internal fun rememberCountryNames(): Map<String, String> {
    val context = LocalContext.current
    return remember(context) { CountryNameCache.get(context) }
}

internal fun countryName(code: String, names: Map<String, String>): String =
    names[code] ?: code

@Composable
internal fun regionLabel(region: String): String {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(
        "rankings_region_$region", "string", context.packageName,
    )
    return if (resId != 0) context.getString(resId) else region
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountryDropdown(
    selected: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val names = rememberCountryNames()
    val flagWidthPx = remember(density) {
        with(density) { (16.dp * 1.5f).roundToPx() }.coerceAtLeast(1)
    }
    val flagHeightPx = remember(density) {
        with(density) { 16.dp.roundToPx() }.coerceAtLeast(1)
    }

    LaunchedEffect(flagWidthPx, flagHeightPx) {
        withContext(Dispatchers.IO) {
            preloadCountryFlags(
                context,
                RankingsViewModel.countryCodes,
                flagWidthPx,
                flagHeightPx,
            )
        }
    }

    SelectionDropdown(
        title = stringResource(R.string.rankings_pick_country),
        onDismiss = onDismiss,
        heightFraction = 0.85f,
        content = {
            item(key = "all") {
                SelectionChip(
                    label = stringResource(R.string.rankings_all),
                    isActive = selected == null,
                    onClick = { onSelect(null) },
                )
            }
            for ((region, codes) in RankingsViewModel.countryRegions) {
                item(key = "region_$region") {
                    DropdownSectionHeader(regionLabel(region))
                }
                item(key = "chips_$region") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (codes.isEmpty()) {
                            Text(
                                text = stringResource(R.string.rankings_no_countries),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            for (code in codes) {
                                SelectionChip(
                                    label = countryName(code, names),
                                    isActive = code == selected,
                                    onClick = { onSelect(code) },
                                    cornerRadius = 14.dp,
                                    labelSize = 12,
                                    leading = {
                                        CountryFlagImage(countryCode = code, size = 16.dp)
                                        Spacer(Modifier.width(6.dp))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
internal fun UserTile(
    row: RankingRow,
    onOpen: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val user = row.user

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RectangleShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = user.avatarUrl,
                contentDescription = user.username,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                error = rememberAvatarPlaceholderPainter(),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    user.username ?: stringResource(R.string.common_unknown),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    stringResource(
                        R.string.rankings_row_stats_format,
                        user.countryCode ?: "??",
                        row.globalRank?.toString() ?: stringResource(R.string.common_not_available),
                    ),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.pp_value_format, row.pp.toInt()),
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
            )
        }
    }
}
