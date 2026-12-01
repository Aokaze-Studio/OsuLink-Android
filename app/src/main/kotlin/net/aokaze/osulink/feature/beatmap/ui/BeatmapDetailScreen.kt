/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.beatmap.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.local.BookmarkStore
import net.aokaze.osulink.feature.beatmap.BeatmapDetailViewModel
import net.aokaze.osulink.feature.beatmap.BridgePhase
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.BridgeDockState
import net.aokaze.osulink.ui.components.DifficultyDrawer
import net.aokaze.osulink.ui.components.banner.BannerStyle
import net.aokaze.osulink.ui.components.banner.rememberBannerQueue
import net.aokaze.osulink.ui.components.preview.PreviewErrorScreen
import net.aokaze.osulink.ui.components.preview.PreviewLoadingScreen
import net.aokaze.osulink.ui.components.preview.PreviewScaffold
import net.aokaze.osulink.ui.components.rememberBridgeOnline

@Composable
fun BeatmapDetailScreen(
    beatmapsetId: Int,
    currentUserId: Int?,
    onBack: () -> Unit,
    onOpenProfile: (Int) -> Unit,
    onOpenPairing: () -> Unit,
    viewModel: BeatmapDetailViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pairedBridge by viewModel.bridgePairing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val bridgeOnline = rememberBridgeOnline(pairedBridge)
    val bridgeFailedText = stringResource(R.string.beatmap_bridge_failed)
    val bridgeReadyText = stringResource(R.string.beatmap_bridge_ready)
    val bridgeImportedText = stringResource(R.string.beatmap_bridge_imported)

    val banner = rememberBannerQueue()
    val bannerColorScheme = MaterialTheme.colorScheme
    val successBannerStyle = BannerStyle(
        containerColor = OsuColors.green,
        contentColor = Color.White,
        icon = Icons.Filled.CheckCircle,
    )
    val errorBannerStyle = BannerStyle(
        containerColor = bannerColorScheme.errorContainer,
        contentColor = bannerColorScheme.onErrorContainer,
        icon = Icons.Filled.Warning,
    )
    val bookmarkRemovedStyle = BannerStyle(
        containerColor = OsuColors.amber,
        contentColor = Color(0xFF3A2A00),
        icon = Icons.Filled.CheckCircle,
    )

    LaunchedEffect(state.bridge.phase, state.bridge.message) {
        when (state.bridge.phase) {
            BridgePhase.ERROR -> {
                banner.show(state.bridge.message ?: bridgeFailedText, errorBannerStyle)
            }
            BridgePhase.READY -> {
                banner.show(bridgeReadyText, successBannerStyle)
            }
            BridgePhase.IMPORTED -> {
                banner.show(bridgeImportedText, successBannerStyle)
            }
            else -> Unit
        }
    }

    LaunchedEffect(beatmapsetId) {
        viewModel.load(beatmapsetId, currentUserId)
    }

    if (state.isLoading) {
        PreviewLoadingScreen(onBack = onBack, spinnerSize = 44.dp)
        return
    }

    if (state.error != null || state.beatmapset == null) {
        PreviewErrorScreen(
            message = state.error ?: stringResource(R.string.beatmap_not_available),
            onBack = onBack,
            onRetry = { viewModel.load(beatmapsetId, currentUserId) },
            retrying = state.isLoading,
        )
        return
    }

    val bms = state.beatmapset!!
    val previewUrl = bms.previewUrl

    var difficultyDrawerOpen by remember { mutableStateOf(false) }
    var bookmarked by remember(beatmapsetId) {
        mutableStateOf(BookmarkStore.isBookmarked(beatmapsetId))
    }
    val scope = rememberCoroutineScope()
    val guard = rememberClickGuard()

    val player = getSharedPlayer(context)
    var isPlaying by remember { mutableStateOf(false) }
    var isAudioLoading by remember { mutableStateOf(false) }
    var audioProgress by remember { mutableStateOf(0f) }
    var audioPrepared by remember {
        mutableStateOf(previewUrl != null && preparedPreviewUrl == previewUrl)
    }

    DisposableEffect(Unit) {
        onDispose {
            player.stop()
            player.seekTo(0)
            preparedPreviewUrl = null
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(player, previewUrl) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        isAudioLoading = false
                        isPlaying = player.isPlaying
                    }
                    Player.STATE_ENDED -> {

                        isPlaying = false
                        isAudioLoading = false
                        audioProgress = 0f
                        player.pause()
                        player.seekTo(0)
                    }
                    Player.STATE_BUFFERING -> {
                        if (player.playWhenReady) isAudioLoading = true
                    }
                    Player.STATE_IDLE -> {
                        isPlaying = false
                        isAudioLoading = false
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) isAudioLoading = false
            }
        }
        player.addListener(listener)
        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onPause(owner: androidx.lifecycle.LifecycleOwner) {
                if (player.isPlaying) player.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
        }
    }

    LaunchedEffect(previewUrl) {
        val url = previewUrl ?: return@LaunchedEffect
        if (preparedPreviewUrl == url) {
            audioPrepared = true
            isAudioLoading = false
            return@LaunchedEffect
        }
        isAudioLoading = true
        audioPrepared = false
        runCatching {
            player.stop()
            player.repeatMode = Player.REPEAT_MODE_OFF
            player.clearMediaItems()
            player.setMediaItem(MediaItem.fromUri(url))
            player.prepare()
            preparedPreviewUrl = url
            audioPrepared = true
        }.onFailure {
            isAudioLoading = false
            audioPrepared = false
        }
    }

    LaunchedEffect(isPlaying, previewUrl) {
        if (!isPlaying) {

            return@LaunchedEffect
        }
        while (true) {
            delay(100)
            val duration = player.duration
            if (duration > 0L) {
                audioProgress = (player.currentPosition.toFloat() / duration.toFloat())
                    .coerceIn(0f, 1f)
            }
        }
    }

    val toggleAudio: () -> Unit = {
        val url = previewUrl
        if (url != null && !isAudioLoading) {
            when {
                player.isPlaying -> player.pause()
                audioPrepared && preparedPreviewUrl == url -> {
                    if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
                    player.play()
                }
            }
        }
    }

    val toggleBookmark: () -> Unit = {
        if (guard()) {
            Haptic.perform(context, Haptic.Tap)
            scope.launch {
                val now = BookmarkStore.toggle(
                    beatmapsetId = beatmapsetId,
                    title = bms.title,
                    artist = bms.artist,
                    creator = bms.creator ?: "",
                    coverUrl = bms.covers?.cover2x ?: bms.covers?.cover ?: "",
                    modeCounts = GameModes.countsOf(bms.beatmaps),
                )
                bookmarked = now
                banner.show(
                    context.getString(
                        if (now) R.string.beatmap_saved else R.string.bookmark_removed,
                    ),
                    if (now) successBannerStyle else bookmarkRemovedStyle,
                )
            }
        }
    }

    if (difficultyDrawerOpen) {
        DifficultyDrawer(
            beatmaps = bms.beatmaps,
            selectedId = state.selectedBeatmapId,
            playedIds = state.playedBeatmapIds,
            onSelect = { bmId: Int ->
                viewModel.switchDifficulty(bmId, currentUserId)
                difficultyDrawerOpen = false
            },
            onDismiss = { difficultyDrawerOpen = false },
        )
    }

    val leaderboardEntries = remember(
        state.scores,
        state.myScore,
        state.myScorePosition,
        currentUserId,
    ) {
        buildLeaderboardEntries(
            scores = state.scores,
            myScore = state.myScore,
            myScorePosition = state.myScorePosition,
            currentUserId = currentUserId,
        )
    }

    var importAcknowledged by remember { mutableStateOf(false) }
    LaunchedEffect(state.bridge.phase) {
        if (state.bridge.phase == BridgePhase.IMPORTED) {
            importAcknowledged = false
            delay(3_000)
            importAcknowledged = true
        } else {
            importAcknowledged = false
        }
    }

    val bridgeDockState = when {
        pairedBridge == null -> BridgeDockState.PAIR
        bridgeOnline == false -> BridgeDockState.DISCONNECTED
        state.bridge.phase == BridgePhase.RESOLVING ||
            state.bridge.phase == BridgePhase.DOWNLOADING -> BridgeDockState.DOWNLOADING
        state.bridge.phase == BridgePhase.READY -> BridgeDockState.EXPORT
        state.bridge.phase == BridgePhase.IMPORTING -> BridgeDockState.IMPORTING
        state.bridge.phase == BridgePhase.IMPORTED ->
            if (importAcknowledged) BridgeDockState.DOWNLOAD else BridgeDockState.DONE
        else -> BridgeDockState.DOWNLOAD
    }

    PreviewScaffold(
        onBack = onBack,
        bottomPadding = 84.dp,
        actions = {
            IconButton(onClick = { if (guard()) viewModel.refresh(beatmapsetId, currentUserId) }) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.beatmap_refresh),
                    tint = Color.White,
                )
            }
            IconButton(onClick = {
                if (guard()) {
                    Haptic.perform(context, Haptic.Tap)
                    shareBeatmap(context, bms)
                }
            }) {
                Icon(
                    Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.beatmap_share),
                    tint = Color.White,
                )
            }
            IconButton(onClick = toggleBookmark) {
                AnimatedContent(
                    targetState = bookmarked,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                    label = "bookmarkIcon",
                ) { saved ->
                    Icon(
                        if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(
                            if (saved) R.string.beatmap_saved else R.string.bookmark_add,
                        ),
                        tint = Color.White,
                    )
                }
            }
        },
        dock = {
            BeatmapActionDock(
                isPlaying = isPlaying,
                isAudioLoading = isAudioLoading,
                audioProgress = audioProgress,
                bridge = bridgeDockState,
                bridgeProgress = state.bridge.progress,
                onToggleAudio = toggleAudio,
                onBridgeClick = {
                    if (!guard()) return@BeatmapActionDock
                    Haptic.perform(context, Haptic.Tap)
                    when {
                        pairedBridge == null -> onOpenPairing()
                        bridgeOnline == false -> onOpenPairing()
                        state.bridge.phase == BridgePhase.READY -> viewModel.importToLazer()
                        else -> viewModel.sendToBridge(bms, state.selectedBeatmapId)
                    }
                },
            )
        },
        content = {
            item { DetailCover(bms) }
            item { DetailStatsRow(bms, state.selectedBeatmapId) }
            item {
                DifficultySection(
                    beatmaps = bms.beatmaps,
                    selectedId = state.selectedBeatmapId,
                    onOpenDrawer = { difficultyDrawerOpen = true },
                )
            }
            item {
                CreatorSection(
                    bms = bms,
                    creatorAvatarUrl = state.creatorAvatarUrl,
                    onOpenProfile = onOpenProfile,
                )
            }
            item { InfoSection(bms, state.selectedBeatmapId) }
            item(key = "leaderboard-header") {
                LeaderboardHeader(
                    loading = state.scoresLoading,
                    empty = state.scores.isEmpty() && state.myScore == null,
                )
            }
            itemsIndexed(
                items = leaderboardEntries,
                key = { index, entry -> "score-$index-${entry.score.userId ?: entry.score.score}" },
            ) { index, entry ->
                LeaderboardRowItem(
                    entry = entry,
                    isLast = index == leaderboardEntries.lastIndex,
                    onOpenProfile = { entry.score.userId?.let(onOpenProfile) },
                )
            }
        },
    )
}
