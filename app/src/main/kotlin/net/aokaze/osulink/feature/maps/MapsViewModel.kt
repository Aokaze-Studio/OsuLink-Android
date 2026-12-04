/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.maps

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.data.model.ScoreDto
import net.aokaze.osulink.feature.base.BaseViewModel

data class MapsTabState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    val loaded: Boolean = false,

    val isRefreshing: Boolean = false,
)

class MapsViewModel(application: Application) : BaseViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository

    private val _recent = MutableStateFlow(MapsTabState<ScoreDto>())
    val recent: StateFlow<MapsTabState<ScoreDto>> = _recent.asStateFlow()

    private val _best = MutableStateFlow(MapsTabState<ScoreDto>())
    val best: StateFlow<MapsTabState<ScoreDto>> = _best.asStateFlow()

    private val _mostPlayed = MutableStateFlow(MapsTabState<MostPlayedBeatmapDto>())
    val mostPlayed: StateFlow<MapsTabState<MostPlayedBeatmapDto>> = _mostPlayed.asStateFlow()

    private val _favourite = MutableStateFlow(MapsTabState<BeatmapsetDto>())
    val favourite: StateFlow<MapsTabState<BeatmapsetDto>> = _favourite.asStateFlow()

    private var lastUserId: Int? = null

    init {

        viewModelScope.launch {
            RootRefresh.requests.collect { lastUserId?.let(::refresh) }
        }
    }

    fun load(userId: Int) {
        lastUserId = userId
        loadRecent(userId)
        loadBest(userId)
        loadMostPlayed(userId)
        loadFavourite(userId)
    }

    fun refresh(userId: Int) {
        DataCache.invalidate(DataCache.recentScores(userId))
        DataCache.invalidate(DataCache.bestScores(userId))
        DataCache.invalidate(DataCache.mostPlayed(userId))
        DataCache.invalidate(DataCache.favourites(userId))
        loadRecent(userId, force = true)
        loadBest(userId, force = true)
        loadMostPlayed(userId, force = true)
        loadFavourite(userId, force = true)
    }

    fun loadMoreRecent(userId: Int) = loadMore(
        userId,
        _recent,
        type = "recent",
        pageSize = PAGE_SIZE,
        key = DataCache.recentScores(userId),
    ) { offset -> repository.getUserScores(userId, "recent", limit = PAGE_SIZE, offset = offset) }

    fun loadMoreBest(userId: Int) = loadMore(
        userId,
        _best,
        type = "best",
        pageSize = PAGE_SIZE,
        key = DataCache.bestScores(userId),
    ) { offset -> repository.getUserScores(userId, "best", limit = PAGE_SIZE, offset = offset) }

    fun loadMoreMostPlayed(userId: Int) = loadMore(
        userId,
        _mostPlayed,
        type = "most_played",
        pageSize = PAGE_SIZE,
        key = DataCache.mostPlayed(userId),
    ) { offset -> repository.getMostPlayed(userId, limit = PAGE_SIZE, offset = offset) }

    fun loadMoreFavourite(userId: Int) = loadMore(
        userId,
        _favourite,
        type = "favourite",
        pageSize = PAGE_SIZE,
        key = DataCache.favourites(userId),
    ) { offset -> repository.getFavourites(userId, limit = PAGE_SIZE, offset = offset) }

    private fun loadRecent(userId: Int, force: Boolean = false) = loadFirst(
        _recent,
        key = DataCache.recentScores(userId),
        force = force,
    ) {
        val scores = repository.getUserScores(userId, "recent", limit = PAGE_SIZE, offset = 0)

        syncRecentPlayWidget(scores)
        scores
    }

    private fun syncRecentPlayWidget(scores: List<ScoreDto>) {
        val first = repository.latestPlayedScore(scores)
        if (first != null) {

            net.aokaze.osulink.data.local.WidgetDataStore.updateWithRecentPlay(getApplication(), first)
            net.aokaze.osulink.widget.RecentPlayStateStore.set(
                getApplication(),
                net.aokaze.osulink.widget.RecentPlayStateStore.DATA,
            )
        } else {
            net.aokaze.osulink.widget.RecentPlayStateStore.set(
                getApplication(),
                net.aokaze.osulink.widget.RecentPlayStateStore.EMPTY,
            )
        }
    }

    private fun loadBest(userId: Int, force: Boolean = false) = loadFirst(
        _best,
        key = DataCache.bestScores(userId),
        force = force,
    ) {

        repository.getUserScores(userId, "best", limit = PAGE_SIZE, offset = 0)
    }

    private fun loadMostPlayed(userId: Int, force: Boolean = false) = loadFirst(
        _mostPlayed,
        key = DataCache.mostPlayed(userId),
        force = force,
    ) { repository.getMostPlayed(userId, limit = PAGE_SIZE, offset = 0) }

    private fun loadFavourite(userId: Int, force: Boolean = false) = loadFirst(
        _favourite,
        key = DataCache.favourites(userId),
        force = force,
    ) { repository.getFavourites(userId, limit = PAGE_SIZE, offset = 0) }

    private fun <T> loadFirst(
        state: MutableStateFlow<MapsTabState<T>>,
        key: String,
        force: Boolean,
        loader: suspend () -> List<T>,
    ) {
        viewModelScope.launch {
            if (state.value.loaded && !force) return@launch

            state.value = state.value.copy(
                isLoading = true,
                error = null,
                isRefreshing = state.value.loaded,
            )
            try {
                val items = if (!force && DataCache.has(key)) {
                    DataCache.get(key) ?: emptyList()
                } else {
                    val fresh = loader()
                    DataCache.set(key, fresh)
                    fresh
                }
                state.value = MapsTabState(
                    items = items,
                    hasMore = items.size >= PAGE_SIZE,
                    loaded = true,
                )
            } catch (e: Throwable) {
                state.value = state.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = classify(e),
                    loaded = true,
                )
            }
        }
    }

    private fun <T> loadMore(
        userId: Int,
        state: MutableStateFlow<MapsTabState<T>>,
        type: String,
        pageSize: Int,
        key: String,
        loader: suspend (offset: Int) -> List<T>,
    ) {
        if (state.value.isLoadingMore || !state.value.hasMore || state.value.isLoading) return
        viewModelScope.launch {
            state.value = state.value.copy(isLoadingMore = true)
            try {
                val offset = state.value.items.size
                val more = loader(offset)
                state.value = if (more.isEmpty()) {
                    state.value.copy(isLoadingMore = false, hasMore = false)
                } else {
                    val all = state.value.items + more
                    DataCache.set(key, all)
                    state.value.copy(
                        items = all,
                        isLoadingMore = false,
                        hasMore = more.size >= pageSize,
                    )
                }
            } catch (_: Throwable) {
                state.value = state.value.copy(isLoadingMore = false)
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 100
    }
}
