/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.aokaze.osulink.feature.search.DiscoverRail
import net.aokaze.osulink.feature.search.SearchViewModel
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.SectionDetailLayer

@Composable
fun DiscoverRailScreen(
    rail: DiscoverRail,
    onBack: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit,
    viewModel: SearchViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val data = state.discoverRails.firstOrNull { it.rail == rail }

    LaunchedEffect(rail) {
        viewModel.loadDiscovery()
    }

    SectionDetailLayer(
        title = stringResource(railTitleRes(rail)),
        onBack = onBack,
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.refreshRail(rail) },
    ) {
        items(data?.items.orEmpty(), key = { it.id }) { bms ->
            SectionMapRow(bms = bms, onClick = { onOpenBeatmapDetail(bms.id) })
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )
        }
        if (data == null || data.nextCursor != null) {
            item(key = "loadMore") {
                LaunchedEffect(rail, data?.items?.size) {
                    viewModel.loadMore(rail)
                }
                Box(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OsuSpinner(size = 24.dp)
                }
            }
        }
    }
}
