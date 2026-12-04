/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.home

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.data.model.NewsPostDto
import net.aokaze.osulink.feature.base.BaseViewModel

data class DashboardUiState(
    val news: List<NewsPostDto> = emptyList(),
    val newsLoading: Boolean = false,
    val error: String? = null,
)

class DashboardViewModel(application: Application) : BaseViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init {
        loadNews()

        viewModelScope.launch {
            RootRefresh.requests.collect { loadNews(force = true) }
        }
    }

    fun load() {
        loadNews()
    }

    fun refresh() {
        loadNews(force = true)
    }

    private fun loadNews(force: Boolean = false) {
        if (_state.value.newsLoading) return
        if (!force && _state.value.news.isNotEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(newsLoading = true, error = null) }
            runCatching { repository.getNews() }
                .onSuccess { news ->
                    _state.update { it.copy(news = news, newsLoading = false, error = null) }
                }
                .onFailure { e ->
                    _state.update { it.copy(newsLoading = false, error = classify(e)) }
                }
        }
    }
}
