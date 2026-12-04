/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.feature.base.BaseViewModel

data class ProfileUiState(
    val user: UserDto? = null,
    val bestScores: List<ScoreDto> = emptyList(),
    val mostPlayed: List<MostPlayedBeatmapDto> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

class ProfileViewModel(application: Application) : BaseViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private var loadedUserId: Int? = null

    fun load(userId: Int) {
        if (loadedUserId == userId && _state.value.user != null) return
        loadedUserId = userId

        val cachedUser = DataCache.get<UserDto>(DataCache.profile(userId))
        if (cachedUser != null) {
            _state.value = ProfileUiState(
                user = cachedUser,
                bestScores = DataCache.get<List<ScoreDto>>(DataCache.bestScores(userId))
                    ?: emptyList(),
                mostPlayed = DataCache.get<List<MostPlayedBeatmapDto>>(DataCache.mostPlayed(userId))
                    ?: emptyList(),
                isLoading = false,
            )
        } else {
            _state.value = ProfileUiState(isLoading = true)
        }

        viewModelScope.launch {
            val user = try {
                repository.getUser(userId, cacheKey = net.aokaze.osulink.data.local.DataCache.profile(userId))
            } catch (e: Throwable) {
                _state.value = ProfileUiState(
                    isLoading = false,
                    error = classify(e),
                )
                return@launch
            }

            coroutineScope {
                val bestDeferred = async {
                    runCatching {
                        repository.getUserScores(
                            userId, "best", limit = 100, offset = 0,
                            cacheKey = net.aokaze.osulink.data.local.DataCache.bestScores(userId),
                        )
                    }.getOrDefault(emptyList())
                }
                val mostDeferred = async {
                    runCatching {
                        repository.getMostPlayed(
                            userId, limit = 100, offset = 0,
                            cacheKey = net.aokaze.osulink.data.local.DataCache.mostPlayed(userId),
                        )
                    }.getOrDefault(emptyList())
                }
                val best = bestDeferred.await()
                _state.value = ProfileUiState(
                    user = user,
                    bestScores = best,
                    mostPlayed = mostDeferred.await(),
                    isLoading = false,
                )
            }
        }
    }

    fun refresh(userId: Int) {

        net.aokaze.osulink.data.local.DataCache.invalidate(
            net.aokaze.osulink.data.local.DataCache.profile(userId),
        )
        net.aokaze.osulink.data.local.DataCache.invalidate(
            net.aokaze.osulink.data.local.DataCache.bestScores(userId),
        )
        net.aokaze.osulink.data.local.DataCache.invalidate(
            net.aokaze.osulink.data.local.DataCache.mostPlayed(userId),
        )

        loadedUserId = null
        load(userId)
    }

}
