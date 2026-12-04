/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui.bancho

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import net.aokaze.osulink.R
import net.aokaze.osulink.feature.settings.BanchoStatusViewModel
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.anim.rememberScreenAnimationsEnabled

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanchoStatusScreen(
    onBack: () -> Unit,
    viewModel: BanchoStatusViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val animationsEnabled = rememberScreenAnimationsEnabled()

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) return@LaunchedEffect
        while (true) {
            delay(60_000)
            viewModel.refresh()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_status,
                            title = stringResource(R.string.settings_bancho_status),
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.profile_back),
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::refresh,
                            enabled = !state.loading && !state.refreshing,
                        ) {
                            if (state.refreshing) {
                                OsuSpinner(size = 20.dp, withBox = false)
                            } else {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.bancho_status_refresh),
                                )
                            }
                        }
                    },
                )
                HeaderDivider()
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.status != null -> BanchoStatusContent(
                    state = state,
                    animationsEnabled = animationsEnabled,
                )

                state.error -> ErrorState(
                    message = state.errorMessage
                        ?: stringResource(R.string.bancho_status_error),
                    onRetry = viewModel::load,
                )

                else -> BanchoStatusLoading()
            }
        }
    }
}

@Composable
internal fun BanchoStatusLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        OsuSpinner(size = 42.dp)
    }
}
