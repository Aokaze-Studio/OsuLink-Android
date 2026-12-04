/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.rankings

import android.app.Application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.model.RankingEntryDto
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.feature.base.BaseViewModel

data class RankingRow(
    val user: UserDto,
    val globalRank: Int? = null,
    val pp: Double = 0.0,
)

data class RankingsUiState(
    val rows: List<RankingRow> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,

    val isRefreshing: Boolean = false,

    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val isSearchingApi: Boolean = false,
    val searchResults: List<RankingRow> = emptyList(),

    val hasSearched: Boolean = false,
) {

    val displayRows: List<RankingRow>
        get() = when {
            searchQuery.isEmpty() -> rows
            !hasSearched -> rows
            isSearchingApi -> rows
            searchResults.isNotEmpty() -> searchResults
            else -> emptyList()
        }
}

class RankingsViewModel(application: Application) : BaseViewModel(application) {

    private val container = (application as OsuLinkApp).container
    private val repository = container.contentRepository

    private val _state = MutableStateFlow(RankingsUiState())
    val state: StateFlow<RankingsUiState> = _state.asStateFlow()

    private var page = 1
    private var selectedCountry: String? = null
    private var searchJob: Job? = null

    val selectedCountryCode: String? get() = selectedCountry

    init {
        loadRankings()

        viewModelScope.launch {
            RootRefresh.requests.collect { refresh() }
        }
    }

    fun selectCountry(country: String?) {
        if (selectedCountry == country) return
        selectedCountry = country
        page = 1
        _state.value = _state.value.copy(rows = emptyList(), error = null)
        loadRankings()
    }

    fun onScrollNearEnd() {
        val s = _state.value

        if (!s.isLoading && !s.isLoadingMore && s.hasMore && s.searchQuery.isEmpty()) {
            page++
            loadRankings()
        }
    }

    fun refresh() {
        DataCache.invalidate(DataCache.rankings("osu", "performance", 1, selectedCountry))
        page = 1
        _state.value = _state.value.copy(error = null, isRefreshing = true)
        loadRankings()
    }

    private fun loadRankings() {
        viewModelScope.launch {
            val s = _state.value
            if (s.isLoading || s.isLoadingMore) return@launch

            val loadingMore = page > 1 && s.rows.isNotEmpty()
            _state.value = if (loadingMore) {
                s.copy(isLoadingMore = true, error = null)
            } else {
                s.copy(isLoading = true, error = null)
            }
            try {
                val cacheKey = DataCache.rankings("osu", "performance", page, selectedCountry)
                val cached = if (page == 1) DataCache.get<List<RankingEntryDto>>(cacheKey) else null
                val entries = if (cached != null) {
                    cached
                } else {
                    val fresh = repository.getRankings(
                        mode = "osu",
                        type = "performance",
                        page = page,
                        country = selectedCountry,
                    )
                    DataCache.set(cacheKey, fresh)
                    fresh
                }
                val rows = entries.map { RankingRow(user = it.user, globalRank = it.globalRank, pp = it.pp) }
                _state.value = if (page == 1) {
                    _state.value.copy(
                        rows = rows,
                        isLoading = false,
                        isLoadingMore = false,
                        isRefreshing = false,
                        hasMore = entries.size >= 50,
                        error = null,
                    )
                } else {
                    _state.value.copy(
                        rows = _state.value.rows + rows,
                        isLoading = false,
                        isLoadingMore = false,
                        isRefreshing = false,
                        hasMore = entries.size >= 50,
                        error = null,
                    )
                }
            } catch (e: Throwable) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    isRefreshing = false,
                    error = classify(e),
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

    fun onQueryChanged(query: String) {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            searchQuery = query,
            hasSearched = false,
            searchResults = emptyList(),
            isSearchingApi = false,
        )
    }

    fun onSearchSubmit() {
        val q = _state.value.searchQuery
        _state.value = _state.value.copy(hasSearched = true)
        if (q.length < 2) {
            _state.value = _state.value.copy(
                searchResults = emptyList(),
                isSearchingApi = false,
            )
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            fetchGlobalSearch(q)
        }
    }

    private suspend fun fetchGlobalSearch(query: String) {
        _state.value = _state.value.copy(isSearchingApi = true)
        try {
            val wrapped = mutableListOf<RankingRow>()
            val id = query.toIntOrNull()
            if (id != null) {

                try {
                    val user = repository.getUser(id)
                    wrapped += RankingRow(
                        user = user,
                        globalRank = user.statistics?.globalRank,
                        pp = user.statistics?.pp ?: 0.0,
                    )
                } catch (_: Throwable) {
                    wrapped += RankingRow(
                        user = UserDto(id = id, username = "User #$id"),
                    )
                }
            } else {

                try {
                    val user = repository.getUserByUsername(query)
                    wrapped += RankingRow(
                        user = user,
                        globalRank = user.statistics?.globalRank,
                        pp = user.statistics?.pp ?: 0.0,
                    )
                } catch (_: Throwable) {

                    val results = repository.searchUsers(query)
                    wrapped += results.map {
                        RankingRow(
                            user = it,
                            globalRank = it.statistics?.globalRank,
                            pp = it.statistics?.pp ?: 0.0,
                        )
                    }
                }
            }
            _state.value = _state.value.copy(
                searchResults = wrapped,
                isSearchingApi = false,
            )
        } catch (_: Throwable) {
            _state.value = _state.value.copy(isSearchingApi = false)
        }
    }

    fun closeSearch() {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            isSearchOpen = false,
            searchQuery = "",
            hasSearched = false,
            searchResults = emptyList(),
            isSearchingApi = false,
        )
    }

    fun clearSearchQuery() {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            searchQuery = "",
            hasSearched = false,
            searchResults = emptyList(),
            isSearchingApi = false,
        )
    }

    companion object {

        private val regionCodes = linkedMapOf(
            "asia" to listOf(
                "AE", "AM", "AZ", "BD", "BH", "BN", "BT", "CN", "GE", "HK", "ID",
                "IL", "IN", "IQ", "IR", "JO", "JP", "KG", "KH", "KP", "KR", "KW",
                "KZ", "LA", "LB", "LK", "MM", "MN", "MO", "MV", "MY", "NP", "OM",
                "PH", "PK", "PS", "QA", "SA", "SG", "SY", "TH", "TJ", "TL", "TM",
                "TW", "UZ", "VN", "YE",
            ),
            "europe" to listOf(
                "AD", "AL", "AT", "AX", "BA", "BE", "BG", "BY", "CH", "CY", "CZ",
                "DE", "DK", "EE", "ES", "FI", "FO", "FR", "GB", "GG", "GI", "GR",
                "HR", "HU", "IE", "IM", "IS", "IT", "JE", "LI", "LT", "LU", "LV",
                "MC", "MD", "ME", "MK", "MT", "NL", "NO", "PL", "PT", "RE", "RO",
                "RS", "RU", "SI", "SJ", "SK", "SM", "TR", "UA", "VA", "XK",
            ),
            "north_america" to listOf(
                "AG", "AI", "AW", "BB", "BL", "BM", "BQ", "BS", "BZ", "CA", "CR",
                "CU", "CW", "DM", "DO", "GD", "GL", "GP", "GT", "HN", "HT", "JM",
                "KN", "KY", "LC", "MF", "MQ", "MS", "MX", "NI", "PA", "PM", "PR",
                "SV", "SX", "TC", "TT", "US", "VC", "VG", "VI",
            ),
            "south_america" to listOf(
                "AR", "BO", "BR", "CL", "CO", "EC", "FK", "GF", "GY", "PE", "PY",
                "SR", "UY", "VE",
            ),
            "africa" to listOf(
                "AO", "BF", "BI", "BJ", "BW", "CD", "CF", "CG", "CI", "CM", "CV",
                "DJ", "DZ", "EG", "EH", "ER", "ET", "GA", "GH", "GM", "GN", "GQ",
                "GW", "KE", "KM", "LR", "LS", "LY", "MA", "MG", "ML", "MR", "MW",
                "MZ", "NA", "NE", "NG", "RE", "RW", "SC", "SD", "SH", "SL", "SN",
                "SO", "SS", "ST", "SZ", "TD", "TG", "TN", "TZ", "UG", "YT", "ZA",
                "ZM", "ZW",
            ),
            "oceania" to listOf(
                "AS", "AU", "CK", "FM", "FJ", "GU", "KI", "MH", "MP", "NC", "NF",
                "NR", "NU", "NZ", "PF", "PG", "PN", "PW", "SB", "TK", "TO", "TV",
                "VU", "WF", "WS",
            ),
        )

        private val fallbackCountries = listOf(
            "ID", "JP", "KR", "US", "GB", "DE", "FR", "BR", "CA", "AU", "RU", "CN",
        )

        private val flagsAvailable: Set<String> by lazy {
            runCatching {
                net.aokaze.osulink.R.drawable::class.java.fields
                    .mapNotNull { f ->
                        f.name
                            .takeIf { it.startsWith("flag_") }
                            ?.removePrefix("flag_")
                            ?.uppercase()
                    }
                    .filter { it.length == 2 && it.all { c -> c in 'A'..'Z' } }
                    .toSet()
            }.getOrDefault(emptySet())
        }

        val countryRegions: LinkedHashMap<String, List<String>> by lazy {
            val safeFlags = flagsAvailable.ifEmpty { fallbackCountries.toSet() }
            val map = LinkedHashMap<String, List<String>>()
            for ((region, codes) in regionCodes) {
                map[region] = codes.filter { it in safeFlags }
            }
            val covered = map.values.flatten().toSet()
            val leftovers = (safeFlags - covered).sorted()
            if (leftovers.isNotEmpty()) map["other"] = leftovers
            map
        }

        val countryCodes: List<String> by lazy {
            countryRegions.values.flatten().ifEmpty { fallbackCountries }
        }
    }
}
