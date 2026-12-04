/* GNU Affero General Public License v3.0
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.model.BeatmapDto
import net.aokaze.osulink.ui.components.ActionCircle
import net.aokaze.osulink.ui.components.BridgeActionButton
import net.aokaze.osulink.ui.components.BridgeDockState
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@Composable
internal fun DifficultySection(
    beatmaps: List<BeatmapDto>,
    selectedId: Int?,
    onOpenDrawer: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val current = beatmaps.firstOrNull { it.id == selectedId } ?: beatmaps.firstOrNull()

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.beatmap_mode))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (current != null) {
                Icon(
                    painter = painterResource(GameModes.iconRes(current.mode)),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        current.version,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(R.string.maps_star_format, current.difficultyRating),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.primary,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            Text(
                stringResource(R.string.beatmap_difficulties, beatmaps.size),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenDrawer)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
internal fun BeatmapActionDock(
    isPlaying: Boolean,
    isAudioLoading: Boolean,
    audioProgress: Float,
    bridge: BridgeDockState,
    bridgeProgress: Float,
    onToggleAudio: () -> Unit,
    onBridgeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    val smoothAudioProgress by animateFloatAsState(
        targetValue = audioProgress,
        animationSpec = tween(durationMillis = 180, easing = LinearEasing),
        label = "audioProgressRing",
    )
    val smoothBridgeProgress by animateFloatAsState(
        targetValue = if (bridge == BridgeDockState.DOWNLOADING) bridgeProgress else 0f,
        animationSpec = tween(durationMillis = 700, easing = LinearEasing),
        label = "bridgeProgressRing",
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ActionCircle(
            size = 52.dp,
            container = colorScheme.primary,
            content = colorScheme.onPrimary,
            progress = smoothAudioProgress,
            enabled = !isAudioLoading,
            onClick = onToggleAudio,
        ) {
            when {
                isAudioLoading -> OsuSpinner(size = 20.dp)
                else -> AnimatedContent(
                    targetState = isPlaying,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                    },
                    label = "playPauseIcon",
                ) { playing ->
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playing) R.string.beatmap_pause else R.string.beatmap_play_preview,
                        ),
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(if (playing) 24.dp else 26.dp),
                    )
                }
            }
        }

        val bridgeBusy = bridge == BridgeDockState.DOWNLOADING || bridge == BridgeDockState.IMPORTING
        BridgeActionButton(
            state = bridge,
            progress = smoothBridgeProgress,
            enabled = !bridgeBusy,
            onClick = onBridgeClick,
        )
    }
}
