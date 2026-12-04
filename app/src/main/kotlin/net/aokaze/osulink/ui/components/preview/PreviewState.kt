/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.OsuSpinner

@Composable
fun PreviewLoadingScreen(
    onBack: () -> Unit,
    spinnerSize: Dp = 48.dp,
) {
    PreviewScaffold(
        onBack = onBack,
        bottomPadding = 0.dp,
    ) {
        item {
            Box(
                modifier = Modifier.fillParentMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                OsuSpinner(size = spinnerSize)
            }
        }
    }
}

@Composable
fun PreviewErrorScreen(
    message: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    retrying: Boolean = false,
) {
    PreviewScaffold(
        onBack = onBack,
        bottomPadding = 0.dp,
    ) {
        item {
            ErrorState(
                message = message,
                onRetry = onRetry,
                isLoading = retrying,
                modifier = Modifier.fillParentMaxSize(),
            )
        }
    }
}
