/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.data.bridge.PairedBridge
import net.aokaze.osulink.data.model.SkinDetail
import net.aokaze.osulink.data.model.SkinDto

enum class SkinDownloadPhase {
    IDLE,
    RESOLVING,
    DOWNLOADING,
    READY,
    IMPORTING,
    IMPORTED,
    ERROR,
}

data class SkinDetailUiState(
    val detail: SkinDetail? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val phase: SkinDownloadPhase = SkinDownloadPhase.IDLE,
    val progress: Float = 0f,
    val message: String? = null,
)

class SkinDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.skinRepository
    private val bridgeRepository = container.bridgeRepository
    private val app = getApplication<Application>()

    private val _state = MutableStateFlow(SkinDetailUiState())
    val state: StateFlow<SkinDetailUiState> = _state.asStateFlow()

    val pairing: StateFlow<PairedBridge?> = bridgeRepository.pairing

    private var loadedSlug: String? = null
    private var pollJob: Job? = null
    private var jobId: String? = null
    private var bridgeTarget: PairedBridge? = null

    fun load(skin: SkinDto, force: Boolean = false) {
        if (!force && loadedSlug == skin.slug && _state.value.detail != null) return
        loadedSlug = skin.slug
        if (!force) {
            pollJob?.cancel()
            jobId = null
            _state.value = SkinDetailUiState(loading = true)
        } else {
            _state.update { it.copy(loading = true, error = null) }
        }

        viewModelScope.launch {
            runCatching { repository.getSkinDetail(skin) }
                .onSuccess { detail ->
                    _state.update {
                        it.copy(detail = detail, loading = false, error = null)
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: app.getString(R.string.skin_detail_error),
                        )
                    }
                }
        }
    }

    fun download() {
        val detail = _state.value.detail ?: return
        val url = detail.downloadUrl ?: run {
            _state.update {
                it.copy(
                    phase = SkinDownloadPhase.ERROR,
                    message = app.getString(R.string.skin_download_link_missing),
                )
            }
            return
        }
        val bridge = bridgeRepository.current()
        if (bridge == null) {
            _state.update {
                it.copy(
                    phase = SkinDownloadPhase.ERROR,
                    message = app.getString(R.string.beatmap_bridge_not_paired),
                )
            }
            return
        }
        if (_state.value.phase == SkinDownloadPhase.RESOLVING ||
            _state.value.phase == SkinDownloadPhase.DOWNLOADING
        ) {
            return
        }

        pollJob?.cancel()
        jobId = null
        bridgeTarget = bridge
        _state.update {
            it.copy(phase = SkinDownloadPhase.DOWNLOADING, progress = 0f, message = null)
        }

        pollJob = viewModelScope.launch {
            try {
                _state.update { it.copy(phase = SkinDownloadPhase.RESOLVING, progress = 0f) }
                if (!bridgeRepository.testConnection()) {
                    _state.update {
                        it.copy(
                            phase = SkinDownloadPhase.ERROR,
                            message = app.getString(R.string.beatmap_bridge_disconnected),
                        )
                    }
                    return@launch
                }

                val job = bridgeRepository.enqueueDownload(
                    bridge = bridge,
                    beatmapsetId = 0,
                    beatmapId = null,
                    mode = detail.modes.firstOrNull(),
                    title = detail.summary.name,
                    artist = detail.creator,
                    downloadUrl = url,
                    kind = "skin",
                )
                jobId = job.id
                _state.update {
                    it.copy(
                        phase = SkinDownloadPhase.DOWNLOADING,
                        progress = job.progress.toFloat(),
                    )
                }

                while (true) {
                    delay(700)
                    val status = bridgeRepository.getJob(bridge, job.id)
                    when (status.status) {
                        "ready" -> {
                            _state.update {
                                it.copy(phase = SkinDownloadPhase.READY, progress = 1f)
                            }
                            importToGame()
                            return@launch
                        }
                        "error" -> {
                            _state.update {
                                it.copy(
                                    phase = SkinDownloadPhase.ERROR,
                                    message = status.error,
                                )
                            }
                            return@launch
                        }
                        else -> {
                            _state.update {
                                it.copy(
                                    phase = SkinDownloadPhase.DOWNLOADING,
                                    progress = status.progress.toFloat(),
                                )
                            }
                        }
                    }
                }
            } catch (error: Exception) {
                val message = error.message.orEmpty()
                val disconnected = message.contains("connect", true) ||
                    message.contains("timeout", true) ||
                    message.contains("refused", true) ||
                    message.contains("unreachable", true)
                _state.update {
                    it.copy(
                        phase = SkinDownloadPhase.ERROR,
                        message = if (disconnected) {
                            app.getString(R.string.beatmap_bridge_disconnected)
                        } else {
                            error.message ?: app.getString(R.string.skin_download_error)
                        },
                    )
                }
            }
        }
    }

    fun importToGame() {
        val bridge = bridgeTarget ?: bridgeRepository.current() ?: return
        val id = jobId ?: return
        if (_state.value.phase != SkinDownloadPhase.READY) return

        viewModelScope.launch {
            _state.update { it.copy(phase = SkinDownloadPhase.IMPORTING) }
            runCatching { bridgeRepository.importJob(bridge, id) }
                .onSuccess { result ->
                    bridgeTarget = null
                    _state.update {
                        it.copy(
                            phase = SkinDownloadPhase.IMPORTED,
                            message = result.message,
                        )
                    }
                }
                .onFailure { error ->
                    val message = error.message.orEmpty()
                    val disconnected = message.contains("connect", true) ||
                        message.contains("timeout", true) ||
                        message.contains("refused", true) ||
                        message.contains("unreachable", true)
                    _state.update {
                        it.copy(
                            phase = SkinDownloadPhase.ERROR,
                            message = if (disconnected) {
                                app.getString(R.string.beatmap_bridge_disconnected)
                            } else {
                                error.message ?: app.getString(R.string.skin_download_error)
                            },
                        )
                    }
                }
        }
    }
}
