/* MIT License
Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionDivider()
        SectionTitle(stringResource(R.string.beatmap_mode))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GameModes.ALL.forEach { mode ->
                    val count = beatmaps.count { GameModes.keyOf(it.mode) == mode.key }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            painter = painterResource(mode.iconRes),
                            contentDescription = mode.label,
                            tint = if (count > 0) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "$count",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (count > 0) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledTonalButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        Icons.Rounded.Speed,
                        contentDescription = stringResource(R.string.beatmap_difficulty),
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "${beatmaps.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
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
