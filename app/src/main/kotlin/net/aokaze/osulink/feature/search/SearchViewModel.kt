/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.BeatmapsetDto
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.base.BaseViewModel

enum class SearchTab { BEATMAPS, SKINS }

enum class DiscoverRail(val sort: String) {

    NEW("ranked_desc"),

    RECOMMENDED("rating_desc"),

    POPULAR("plays_desc"),
}

data class DiscoverRailData(
    val rail: DiscoverRail,
    val items: List<BeatmapsetDto>,

    val nextCursor: String? = null,
)

data class SearchUiState(
    val tab: SearchTab = SearchTab.BEATMAPS,
    val isSearchOpen: Boolean = false,
    val query: String = "",
    val beatmaps: List<BeatmapsetDto> = emptyList(),
    val isLoading: Boolean = false,

    val isRefreshing: Boolean = false,

    val hasSearched: Boolean = false,
    val error: String? = null,

    val discoverRails: List<DiscoverRailData> = emptyList(),
    val discoverLoading: Boolean = false,

    val discoverLoadingMore: Boolean = false,
    val discoverError: String? = null,

    val skins: List<SkinDto> = emptyList(),
    val skinsLoading: Boolean = false,
    val skinsError: String? = null,
    val skinQuery: String = "",

    val selectedSkin: SkinDto? = null,
    val skinDetailOpen: Boolean = false,
)

class SearchViewModel(application: Application) : BaseViewModel(application) {

    private val repository = (application as OsuLinkApp).container.contentRepository
    private val skinRepository = (application as OsuLinkApp).container.skinRepository

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun openSkin(skin: SkinDto) {
        _state.value = _state.value.copy(selectedSkin = skin, skinDetailOpen = true)
    }

    fun closeSkin() {
        _state.value = _state.value.copy(skinDetailOpen = false)
    }

    fun loadMore(rail: DiscoverRail) {
        val current = _state.value
        val data = current.discoverRails.firstOrNull { it.rail == rail } ?: return
        val cursor = data.nextCursor ?: return
        if (current.discoverLoadingMore) return
        viewModelScope.launch {
            _state.value = _state.value.copy(discoverLoadingMore = true)
            try {
                val page = repository.discoverBeatmapsetsPage(
                    sort = rail.sort,
                    cursor = cursor,
                )
                val known = data.items.mapTo(HashSet()) { it.id }
                val fresh = page.items.filterNot { it.id in known }
                _state.value = _state.value.copy(
                    discoverRails = _state.value.discoverRails.map {
                        if (it.rail == rail) {
                            it.copy(
                                items = it.items + fresh,
                                nextCursor = page.nextCursor,
                            )
                        } else {
                            it
                        }
                    },
                    discoverLoadingMore = false,
                )
            } catch (e: Throwable) {
                _state.value = _state.value.copy(discoverLoadingMore = false)
            }
        }
    }

    fun loadDiscovery(force: Boolean = false) {
        if (_state.value.discoverLoading) return
        if (!force && _state.value.discoverRails.isNotEmpty()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                discoverLoading = true,
                discoverError = null,
                isRefreshing = force,
            )
            val rails = mutableListOf<DiscoverRailData>()
            var failure: String? = null
            DiscoverRail.entries.forEach { rail ->
                try {
                    val page = repository.discoverBeatmapsetsPage(
                        sort = rail.sort,
                        cacheKey = DataCache.discoverBeatmaps(rail.sort),
                        force = force,
                    )
                    if (page.items.isNotEmpty()) {
                        rails += DiscoverRailData(
                            rail = rail,
                            items = page.items,
                            nextCursor = page.nextCursor,
                        )
                    }
                } catch (e: Throwable) {
                    if (failure == null) failure = classify(e)
                }
            }
            _state.value = _state.value.copy(
                discoverRails = rails,
                discoverLoading = false,
                isRefreshing = false,

                discoverError = if (rails.isEmpty()) failure else null,
            )
        }
    }

    fun refreshRail(rail: DiscoverRail) {
        if (_state.value.isRefreshing) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isRefreshing = true)
            runCatching {
                repository.discoverBeatmapsetsPage(
                    sort = rail.sort,
                    cacheKey = DataCache.discoverBeatmaps(rail.sort),
                    force = true,
                )
            }.onSuccess { page ->
                _state.value = _state.value.copy(
                    discoverRails = _state.value.discoverRails.map {
                        if (it.rail == rail) {
                            it.copy(items = page.items, nextCursor = page.nextCursor)
                        } else {
                            it
                        }
                    },
                    isRefreshing = false,
                )
            }.onFailure {
                _state.value = _state.value.copy(isRefreshing = false)
            }
        }
    }

    fun selectTab(tab: SearchTab) {
        val current = _state.value
        if (current.tab == tab) return

        val hadQuery = current.query.isNotBlank() || current.skinQuery.isNotBlank()
        if (hadQuery) {
            searchJob?.cancel()
            _state.value = current.copy(
                tab = tab,
                isSearchOpen = false,
                query = "",
                skinQuery = "",
                beatmaps = emptyList(),
                isLoading = false,
                isRefreshing = false,
                hasSearched = false,
                error = null,
            )
        } else {
            _state.value = current.copy(tab = tab)
        }

        if (tab == SearchTab.SKINS) loadSkins()
    }

    fun loadSkins(force: Boolean = false) {
        val current = _state.value
        if (current.skinsLoading) return
        if (!force && current.skins.isNotEmpty()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(skinsLoading = true, skinsError = null)
            runCatching { skinRepository.getSkins(force = force) }
                .onSuccess { skins ->
                    _state.value = _state.value.copy(
                        skins = skins,
                        skinsLoading = false,
                        skinsError = null,
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        skinsLoading = false,
                        skinsError = classify(it),
                    )
                }
        }
    }

    fun toggleSearch() {
        if (_state.value.isSearchOpen) {
            closeSearch()
        } else {
            _state.value = _state.value.copy(isSearchOpen = true)
        }
    }

    fun closeSearch() {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            isSearchOpen = false,
            query = "",
            beatmaps = emptyList(),
            isLoading = false,
            isRefreshing = false,
            hasSearched = false,
            error = null,
            skinQuery = "",
        )
    }

    fun onQueryChanged(query: String) {
        if (query.isBlank()) {
            clearQuery()
            return
        }
        _state.value = _state.value.copy(query = query, error = null)
    }

    fun submit() {
        val query = _state.value.query.trim()
        if (query.isEmpty()) return
        if (_state.value.tab == SearchTab.SKINS) {
            _state.value = _state.value.copy(skinQuery = query)
            return
        }
        launchSearch(query, force = false)
    }

    fun retry() {
        if (_state.value.tab != SearchTab.BEATMAPS) return
        val query = _state.value.query.trim()
        if (query.isEmpty()) return
        launchSearch(query, force = true)
    }

    fun clearQuery() {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            query = "",
            beatmaps = emptyList(),
            isLoading = false,
            isRefreshing = false,
            hasSearched = false,
            error = null,
            skinQuery = "",
        )
    }

    private fun launchSearch(query: String, force: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(query, force) }
    }

    private suspend fun runSearch(query: String, force: Boolean) {
        _state.value = _state.value.copy(
            isLoading = true,
            isRefreshing = force,
            hasSearched = true,
            error = null,
        )
        try {

            val items = repository.searchBeatmapsets(
                query = query,
                cacheKey = DataCache.beatmapSearch(query),
                force = force,
            )
            _state.value = _state.value.copy(
                beatmaps = items,
                isLoading = false,
                isRefreshing = false,
            )
        } catch (e: Throwable) {
            _state.value = _state.value.copy(
                isLoading = false,
                isRefreshing = false,
                error = classify(e),
            )
        }
    }
}
