/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.pairing.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.data.bridge.DiscoveredBridge
import net.aokaze.osulink.data.bridge.PairedBridge
import net.aokaze.osulink.ui.components.ConfirmDialog
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.SectionLabel
import net.aokaze.osulink.ui.components.banner.bannerErrorStyle
import net.aokaze.osulink.ui.components.banner.bannerInfoStyle
import net.aokaze.osulink.ui.components.banner.rememberBannerQueue

private data class PairingNotice(val text: String, val pink: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairingScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val container = (context.applicationContext as OsuLinkApp).container
    val linkClient = container.linkClient
    val bridgeRepository = container.bridgeRepository

    val paired by bridgeRepository.pairing.collectAsStateWithLifecycle()
    val pairedBridges by bridgeRepository.pairings.collectAsStateWithLifecycle()
    val activeOnline by bridgeRepository.online.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var devices by remember { mutableStateOf<List<DiscoveredBridge>>(emptyList()) }
    var scannedOnce by remember { mutableStateOf(false) }
    val detected = devices.filter { device ->
        pairedBridges.none { saved -> saved.deviceId == device.deviceId }
    }
    var connectingDeviceId by remember { mutableStateOf<String?>(null) }
    val connecting = connectingDeviceId != null
    var cancelRequested by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<PairingNotice?>(null) }
    val banner = rememberBannerQueue()
    var confirmUnpair by remember { mutableStateOf<PairedBridge?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        onDispose { linkClient.cancelPairing() }
    }

    LaunchedEffect(lifecycleOwner, connecting) {
        if (connecting) return@LaunchedEffect

        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            delay(200L)
            var emptyScans = 0

            while (isActive) {
                val found = try {
                    linkClient.discover(timeoutMillis = 1_400L)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    emptyList()
                }

                if (found != devices) devices = found
                scannedOnce = true
                emptyScans = if (found.isEmpty()) (emptyScans + 1).coerceAtMost(3) else 0

                delay(
                    when {
                        found.isNotEmpty() -> 3_000L
                        emptyScans <= 1 -> 2_500L
                        emptyScans == 2 -> 5_000L
                        else -> 8_000L
                    },
                )
            }
        }
    }

    fun cancelPairing() {
        cancelRequested = true
        linkClient.cancelPairing()
        connectingDeviceId = null
    }

    fun connect(target: DiscoveredBridge) {
        if (connecting) return

        notice = null
        cancelRequested = false
        connectingDeviceId = target.deviceId
        scope.launch {
            val result = linkClient.pair(target)
            connectingDeviceId = null
            val pairedBridge = result.getOrNull()
            if (pairedBridge != null) {
                bridgeRepository.adopt(pairedBridge)
                notice = null
            } else if (!cancelRequested) {
                val rejected = result.exceptionOrNull()?.message == "rejected"
                notice = PairingNotice(
                    when {
                        rejected && target.name.isNotBlank() -> context.getString(
                            R.string.pairing_rejected_named,
                            target.name,
                        )
                        rejected -> context.getString(R.string.pairing_rejected)
                        else -> context.getString(R.string.pairing_failed)
                    },
                    pink = rejected,
                )
            }
        }
    }

    val infoBannerStyle = bannerInfoStyle()
    val errorBannerStyle = bannerErrorStyle()

    LaunchedEffect(notice) {
        val current = notice ?: return@LaunchedEffect
        banner.show(
            current.text,
            if (current.pink) infoBannerStyle else errorBannerStyle,
        )
        notice = null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            ScreenTitle(
                                iconRes = R.drawable.ic_osulink,
                                title = stringResource(R.string.settings_pairing_title),
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    Icons.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.pairing_back),
                                )
                            }
                        },
                    )
                    HeaderDivider()
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(stringResource(R.string.pairing_detected_section))
                        }
                    }

                    if (!scannedOnce) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OsuSpinner(size = 16.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.pairing_detected_loading_title),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (scannedOnce && pairedBridges.isEmpty() && detected.isEmpty()) {
                                EmptyDeviceCard(
                                    title = stringResource(R.string.pairing_detected_empty_title),
                                    hint = stringResource(R.string.pairing_detected_hint),
                                )
                            }
                            pairedBridges.forEach { bridge ->
                                val isActive = bridge.key == paired?.key
                                val online = if (isActive) {
                                    activeOnline
                                } else {
                                    devices.any { it.deviceId == bridge.deviceId }
                                }
                                BridgeDeviceRow(
                                    name = bridge.name,
                                    status = stringResource(
                                        when {
                                            isActive && online == false -> {
                                                R.string.pairing_active_not_connected
                                            }
                                            isActive -> R.string.pairing_active_connected
                                            online == true -> R.string.pairing_tap_to_use
                                            else -> R.string.pairing_offline
                                        },
                                    ),
                                    statusColor = when {
                                        isActive && online == true -> osuPink(context)
                                        isActive && online == false -> {
                                            MaterialTheme.colorScheme.error
                                        }
                                        isActive -> MaterialTheme.colorScheme.onSurfaceVariant
                                        online == true -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    version = bridge.version,
                                    os = bridge.os,
                                    waiting = connectingDeviceId == bridge.deviceId,
                                    onClick = if (isActive) {
                                        null
                                    } else {
                                        { bridgeRepository.select(bridge) }
                                    },
                                    onForget = { confirmUnpair = bridge },
                                    onCancelWait = { cancelPairing() },
                                )
                            }
                            detected.forEach { bridge ->
                                val isThisConnecting = connectingDeviceId == bridge.deviceId
                                BridgeDeviceRow(
                                    name = bridge.name,
                                    status = stringResource(R.string.pairing_tap_to_use),
                                    statusColor = if (connecting) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        osuPink(context)
                                    },
                                    version = bridge.version,
                                    os = bridge.os,
                                    waiting = isThisConnecting,
                                    onClick = { if (!connecting) connect(bridge) },
                                    onCancelWait = if (isThisConnecting) {
                                        { cancelPairing() }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    confirmUnpair?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.pairing_unpair_title),
            text = stringResource(R.string.pairing_unpair_desc),
            confirmLabel = stringResource(R.string.pairing_unpair_confirm),
            dismissLabel = stringResource(R.string.settings_cancel),
            onConfirm = {
                confirmUnpair = null
                bridgeRepository.remove(target)
            },
            onDismiss = { confirmUnpair = null },
        )
    }

}
