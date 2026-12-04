/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.data.remote.classifyError
import net.aokaze.osulink.data.repository.BanchoStatus

data class BanchoStatusUiState(
    val status: BanchoStatus? = null,
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val error: Boolean = false,
    val errorMessage: String? = null,
)

class BanchoStatusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as OsuLinkApp).container.banchoStatusRepository

    private val _state = MutableStateFlow(BanchoStatusUiState())
    val state: StateFlow<BanchoStatusUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        fetch(initial = true)
    }

    fun refresh() {
        fetch(initial = false)
    }

    private fun fetch(initial: Boolean) {
        val current = _state.value
        if (current.loading || current.refreshing) return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    loading = initial && it.status == null,
                    refreshing = !initial || it.status != null,
                    error = false,
                    errorMessage = null,
                )
            }

            runCatching { repository.getStatus() }
                .onSuccess { status ->
                    _state.update {
                        it.copy(
                            status = status,
                            loading = false,
                            refreshing = false,
                            error = false,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->

                    val message = classifyError(getApplication(), throwable).message
                    _state.update {
                        it.copy(
                            loading = false,
                            refreshing = false,
                            error = true,
                            errorMessage = message,
                        )
                    }
                }
        }
    }
}
