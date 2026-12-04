/* GNU Affero General Public License v3.0
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.model.BeatmapDto

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DifficultyDrawer(
    beatmaps: List<BeatmapDto>,
    selectedId: Int?,
    playedIds: Set<Int>,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    SelectionDropdown(
        title = stringResource(R.string.beatmap_difficulties, beatmaps.size),
        onDismiss = onDismiss,
        heightFraction = 0.5f,
        content = {
            item(key = "difficulties") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (bm in beatmaps) {
                        val played = playedIds.contains(bm.id)
                        SelectionChip(
                            label = bm.version,
                            isActive = bm.id == selectedId,
                            onClick = { onSelect(bm.id) },
                            cornerRadius = 14.dp,
                            labelSize = 12,
                            leading = {
                                Icon(
                                    painter = painterResource(GameModes.iconRes(bm.mode)),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                if (played) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(OsuColors.green),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                            },
                            trailing = {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.maps_star_format, bm.difficultyRating),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.primary,
                                )
                            },
                        )
                    }
                }
            }
        },
    )
}
