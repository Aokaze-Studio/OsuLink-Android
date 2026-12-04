/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.beatmap

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.data.bridge.PairedBridge
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.feature.base.BaseViewModel

enum class BridgePhase { IDLE, RESOLVING, DOWNLOADING, READY, IMPORTING, IMPORTED, ERROR }

data class BridgeUiState(
    val phase: BridgePhase = BridgePhase.IDLE,
    val progress: Float = 0f,
    val message: String? = null,
)

data class BeatmapDetailUiState(
    val beatmapset: BeatmapsetDto? = null,
    val selectedBeatmapId: Int? = null,
    val playedBeatmapIds: Set<Int> = emptySet(),
    val scores: List<ScoreDto> = emptyList(),
    val myScore: ScoreDto? = null,

    val myScorePosition: Int? = null,
    val creatorAvatarUrl: String? = null,
    val isFavourited: Boolean = false,
    val isLoading: Boolean = true,
    val scoresLoading: Boolean = false,
    val error: String? = null,
    val bridge: BridgeUiState = BridgeUiState(),
)

class BeatmapDetailViewModel(application: Application) : BaseViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository
    private val bridgeRepository = container.bridgeRepository

    private val _state = MutableStateFlow(BeatmapDetailUiState())
    val state: StateFlow<BeatmapDetailUiState> = _state.asStateFlow()

    val bridgePairing: StateFlow<PairedBridge?> = bridgeRepository.pairing

    private var loadedBeatmapsetId: Int? = null
    private var bridgePollJob: Job? = null
    private var bridgeJobId: String? = null
    private var bridgeTarget: PairedBridge? = null

    private data class CachedScores(
        val scores: List<ScoreDto>,
        val myScore: ScoreDto?,
        val myPosition: Int?,
    )

    private val scoreCache = mutableMapOf<Int, CachedScores>()

    fun load(beatmapsetId: Int, currentUserId: Int?) {
        if (loadedBeatmapsetId == beatmapsetId && _state.value.beatmapset != null) return
        val sameBeatmapset = loadedBeatmapsetId == beatmapsetId
        val keptBridge = if (sameBeatmapset) _state.value.bridge else BridgeUiState()
        if (!sameBeatmapset) {
            bridgePollJob?.cancel()
            bridgeJobId = null
            bridgeTarget = null
        }
        loadedBeatmapsetId = beatmapsetId
        viewModelScope.launch {
            _state.value = BeatmapDetailUiState(isLoading = true, bridge = keptBridge)
            try {

                val bms = repository.getBeatmapset(
                    beatmapsetId,
                    cacheKey = DataCache.beatmapset(beatmapsetId),
                )
                val beatmaps = bms.beatmaps

                var best = emptyList<ScoreDto>()
                var recent = emptyList<ScoreDto>()
                if (currentUserId != null) {
                    runCatching {
                        best = repository.getUserScores(
                            currentUserId, "best", limit = 100,
                            cacheKey = DataCache.bestScores(currentUserId),
                        )
                    }
                    runCatching {
                        recent = repository.getUserScores(
                            currentUserId, "recent", limit = 50,
                            cacheKey = DataCache.recentScores(currentUserId),
                        )
                    }
                }

                val playedIds = (best + recent)
                    .filter { it.beatmapset?.id == beatmapsetId }
                    .mapNotNull { it.beatmap?.id }
                    .toSet()

                var targetId = (best + recent)
                    .firstOrNull { it.beatmapset?.id == beatmapsetId }
                    ?.beatmap?.id

                if (targetId == null && currentUserId != null) {
                    for (b in beatmaps.take(5)) {
                        if (repository.getUserBeatmapScore(b.id, currentUserId) != null) {
                            targetId = b.id
                            break
                        }
                    }
                }
                targetId = targetId ?: beatmaps.firstOrNull()?.id

                val creatorUserId = bms.creatorId ?: bms.userId
                var creatorAvatar: String? = null
                creatorUserId?.let { creatorId ->
                    runCatching {
                        creatorAvatar = repository.getUser(
                            creatorId,
                            cacheKey = DataCache.profile(creatorId),
                        ).avatarUrl
                    }
                }

                var scores = emptyList<ScoreDto>()
                var myScore: ScoreDto? = null
                var myPosition: Int? = null
                if (targetId != null) {
                    runCatching { scores = repository.getBeatmapScores(targetId, cacheKey = DataCache.beatmapScores(targetId)) }
                    if (currentUserId != null) {
                        val mine = repository.getUserBeatmapScore(
                            targetId,
                            currentUserId,
                            cacheKey = DataCache.userBeatmapScore(targetId, currentUserId),
                        )
                        myScore = mine?.score
                        myPosition = mine?.position
                    }

                    scoreCache[targetId] = CachedScores(scores, myScore, myPosition)
                }

                var favourited = false
                if (currentUserId != null) {
                    runCatching {
                        val favs = repository.getMyFavourites(
                            cacheKey = DataCache.favourites(currentUserId),
                        )
                        favourited = favs.any { it.id == beatmapsetId }
                    }
                }

                _state.value = BeatmapDetailUiState(
                    beatmapset = bms,
                    selectedBeatmapId = targetId,
                    playedBeatmapIds = playedIds,
                    scores = scores,
                    myScore = myScore,
                    myScorePosition = myPosition,
                    creatorAvatarUrl = creatorAvatar,
                    isFavourited = favourited,
                    isLoading = false,
                    error = null,
                    bridge = _state.value.bridge,
                )
            } catch (e: Throwable) {
                _state.value = BeatmapDetailUiState(
                    isLoading = false,
                    error = classify(e),
                    bridge = _state.value.bridge,
                )
            }
        }
    }

    fun refresh(beatmapsetId: Int, currentUserId: Int?) {

        DataCache.invalidate(DataCache.beatmapset(beatmapsetId))
        currentUserId?.let {
            DataCache.invalidate(DataCache.bestScores(it))
            DataCache.invalidate(DataCache.recentScores(it))
        }
        scoreCache.clear()
        DataCache.invalidate(DataCache.beatmapScores(beatmapsetId))
        loadedBeatmapsetId = null
        load(beatmapsetId, currentUserId)
    }

    fun isBridgePaired(): Boolean = bridgeRepository.current() != null

    fun sendToBridge(bms: BeatmapsetDto, beatmapId: Int?) {
        val bridge = bridgeRepository.current()
        if (bridge == null) {
            _state.value = _state.value.copy(
                bridge = BridgeUiState(
                    phase = BridgePhase.ERROR,
                    message = getApplication<Application>().getString(R.string.beatmap_bridge_not_paired),
                ),
            )
            return
        }
        if (_state.value.bridge.phase == BridgePhase.DOWNLOADING) return

        bridgePollJob?.cancel()
        bridgeJobId = null
        bridgeTarget = bridge
        bridgePollJob = viewModelScope.launch {
            if (!bridgeRepository.testConnection()) {
                _state.value = _state.value.copy(
                    bridge = BridgeUiState(
                        phase = BridgePhase.ERROR,
                        message = getApplication<Application>().getString(R.string.beatmap_bridge_disconnected),
                    ),
                )
                return@launch
            }
            _state.value = _state.value.copy(
                bridge = BridgeUiState(phase = BridgePhase.RESOLVING),
            )
            try {
                val selected = bms.beatmaps.firstOrNull { it.id == beatmapId }
                    ?: bms.beatmaps.firstOrNull()

                val sources = bridgeRepository.downloadSources(bms.id)
                val primarySource = sources.firstOrNull()
                if (primarySource == null) {
                    _state.value = _state.value.copy(
                        bridge = BridgeUiState(
                            phase = BridgePhase.ERROR,
                            message = getApplication<Application>().getString(R.string.beatmap_bridge_failed),
                        ),
                    )
                    return@launch
                }
                val job = bridgeRepository.enqueueDownload(
                    bridge = bridge,
                    beatmapsetId = bms.id,
                    beatmapId = selected?.id,
                    mode = selected?.mode,
                    title = bms.title,
                    artist = bms.artist,
                    downloadUrl = primarySource,
                    fallbackUrls = sources.drop(1),
                )
                bridgeJobId = job.id
                _state.value = _state.value.copy(
                    bridge = BridgeUiState(
                        phase = BridgePhase.DOWNLOADING,
                        progress = job.progress.toFloat(),
                    ),
                )

                while (true) {
                    delay(700)
                    val status = bridgeRepository.getJob(bridge, job.id)
                    when (status.status) {
                        "ready" -> {
                            _state.value = _state.value.copy(
                                bridge = BridgeUiState(phase = BridgePhase.READY, progress = 1f),
                            )
                            importToLazer()
                            return@launch
                        }
                        "error" -> {
                            _state.value = _state.value.copy(
                                bridge = BridgeUiState(
                                    phase = BridgePhase.ERROR,
                                    message = status.error,
                                ),
                            )
                            return@launch
                        }
                        else -> {
                            _state.value = _state.value.copy(
                                bridge = BridgeUiState(
                                    phase = BridgePhase.DOWNLOADING,
                                    progress = status.progress.toFloat(),
                                ),
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                val msg = e.message.orEmpty()
                val disconnected = msg.contains("connect", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("refused", ignoreCase = true) ||
                    msg.contains("unreachable", ignoreCase = true)
                _state.value = _state.value.copy(
                    bridge = BridgeUiState(
                        phase = BridgePhase.ERROR,
                        message = if (disconnected) {
                            getApplication<Application>().getString(R.string.beatmap_bridge_disconnected)
                        } else {
                            e.message
                        },
                    ),
                )
            }
        }
    }

    fun importToLazer() {
        val bridge = bridgeTarget ?: bridgeRepository.current() ?: return
        val jobId = bridgeJobId ?: return
        if (_state.value.bridge.phase != BridgePhase.READY) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                bridge = _state.value.bridge.copy(phase = BridgePhase.IMPORTING),
            )
            try {
                val result = bridgeRepository.importJob(bridge, jobId)
                bridgeTarget = null
                _state.value = _state.value.copy(
                    bridge = BridgeUiState(
                        phase = BridgePhase.IMPORTED,
                        progress = 1f,
                        message = result.message,
                    ),
                )
            } catch (e: Exception) {
                val msg = e.message.orEmpty()
                val disconnected = msg.contains("connect", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("refused", ignoreCase = true) ||
                    msg.contains("unreachable", ignoreCase = true)
                _state.value = _state.value.copy(
                    bridge = BridgeUiState(
                        phase = BridgePhase.ERROR,
                        message = if (disconnected) {
                            getApplication<Application>().getString(R.string.beatmap_bridge_disconnected)
                        } else {
                            e.message
                        },
                    ),
                )
            }
        }
    }

    fun switchDifficulty(beatmapId: Int, currentUserId: Int?) {

        val clearedBridge = when (_state.value.bridge.phase) {
            BridgePhase.READY, BridgePhase.IMPORTED, BridgePhase.ERROR -> BridgeUiState()
            else -> _state.value.bridge
        }

        val cached = scoreCache[beatmapId]
        if (cached != null) {
            _state.value = _state.value.copy(
                selectedBeatmapId = beatmapId,
                scores = cached.scores,
                myScore = cached.myScore,
                myScorePosition = cached.myPosition,
                scoresLoading = false,
                bridge = clearedBridge,
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                selectedBeatmapId = beatmapId,
                scoresLoading = true,
                scores = emptyList(),
                myScore = null,
                myScorePosition = null,
                bridge = clearedBridge,
            )
            var scores = emptyList<ScoreDto>()
            runCatching {
                scores = repository.getBeatmapScores(
                    beatmapId,
                    cacheKey = DataCache.beatmapScores(beatmapId),
                )
            }
            val mine = if (currentUserId != null) {
                runCatching {
                    repository.getUserBeatmapScore(
                        beatmapId,
                        currentUserId,
                        cacheKey = DataCache.userBeatmapScore(beatmapId, currentUserId),
                    )
                }.getOrNull()
            } else null
            scoreCache[beatmapId] = CachedScores(scores, mine?.score, mine?.position)
            _state.value = _state.value.copy(
                scores = scores,
                myScore = mine?.score,
                myScorePosition = mine?.position,
                scoresLoading = false,
            )
        }
    }

}
