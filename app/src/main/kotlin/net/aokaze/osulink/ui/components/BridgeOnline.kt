/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.data.bridge.PairedBridge

@Composable
internal fun rememberBridgeOnline(pairing: PairedBridge?): Boolean? {
    val context = LocalContext.current
    val repository = remember(context) {
        (context.applicationContext as OsuLinkApp).container.bridgeRepository
    }
    val online by repository.online.collectAsStateWithLifecycle()

    return when {
        pairing == null -> true
        else -> online
    }
}
