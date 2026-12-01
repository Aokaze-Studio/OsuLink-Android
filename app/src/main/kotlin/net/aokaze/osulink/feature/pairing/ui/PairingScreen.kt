/*
 * MIT License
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
import net.aokaze.osulink.ui.components.banner.BannerStyle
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
    var code by remember { mutableStateOf("") }
    var connectingCode by remember { mutableStateOf(false) }
    var connectingDeviceId by remember { mutableStateOf<String?>(null) }
    val connecting = connectingCode || connectingDeviceId != null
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
        connectingCode = false
        connectingDeviceId = null
    }

    fun connect(target: DiscoveredBridge? = null) {
        if (connecting) return

        val pin = code.trim()
        if (pin.length != 5) {
            notice = PairingNotice(context.getString(R.string.pairing_code_invalid), pink = false)
            return
        }
        val targets = if (target != null) listOf(target) else devices
        if (targets.isEmpty()) {
            notice = PairingNotice(context.getString(R.string.pairing_no_pc_found), pink = false)
            return
        }

        notice = null
        cancelRequested = false
        if (target == null) connectingCode = true else connectingDeviceId = target.deviceId
        scope.launch {
            var paired: PairedBridge? = null
            var sawBadPin = false
            var rejectedBy: DiscoveredBridge? = null
            for (candidate in targets) {
                val result = linkClient.pair(candidate, pin)
                val bridge = result.getOrNull()
                if (bridge != null) {
                    paired = bridge
                    break
                }

                when (result.exceptionOrNull()?.message) {
                    "bad_pin" -> sawBadPin = true
                    "rejected" -> {
                        rejectedBy = candidate
                        break
                    }
                    else -> break
                }
            }
            connectingCode = false
            connectingDeviceId = null
            val rejectedCandidate = rejectedBy
            if (paired != null) {
                bridgeRepository.adopt(paired)
                code = ""
                notice = null
            } else if (!cancelRequested) {

                notice = when {
                    rejectedCandidate != null -> PairingNotice(
                        if (rejectedCandidate.name.isNotBlank()) {
                            context.getString(
                                R.string.pairing_rejected_named,
                                rejectedCandidate.name,
                            )
                        } else {
                            context.getString(R.string.pairing_rejected)
                        },
                        pink = true,
                    )
                    sawBadPin -> PairingNotice(
                        context.getString(R.string.pairing_code_wrong),
                        pink = false,
                    )
                    else -> PairingNotice(
                        context.getString(R.string.pairing_failed),
                        pink = false,
                    )
                }
            }
        }
    }

    val bannerColorScheme = MaterialTheme.colorScheme
    val infoBannerStyle = BannerStyle(
        containerColor = bannerColorScheme.secondaryContainer,
        contentColor = bannerColorScheme.onSecondaryContainer,
        icon = Icons.Filled.Info,
    )
    val errorBannerStyle = BannerStyle(
        containerColor = bannerColorScheme.errorContainer,
        contentColor = bannerColorScheme.onErrorContainer,
        icon = Icons.Filled.Warning,
    )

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
                                iconRes = R.drawable.ic_osu_pairing,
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
                        SectionLabel(
                            stringResource(R.string.pairing_code_section),
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = code,
                                onValueChange = { value ->
                                    if (value.length <= 5 && value.all(Char::isDigit)) {
                                        code = value
                                        notice = null
                                    }
                                },
                                singleLine = true,
                                enabled = !connecting,
                                label = { Text(stringResource(R.string.pairing_code_label)) },
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { if (code.length == 5 && !connecting) connect() },
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(10.dp))
                            BridgeConnectButton(
                                label = stringResource(R.string.pairing_connect),
                                loading = connectingCode,
                                enabled = code.length == 5 && !connecting,
                                onClick = { connect() },
                            )
                        }
                    }

                    item {
                        HeaderDivider(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(stringResource(R.string.pairing_detected_section))
                            Spacer(Modifier.weight(1f))
                            if (devices.isEmpty()) {
                                OsuSpinner(size = 14.dp, withBox = false)
                            }
                        }
                    }

                    if (connectingCode) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OsuSpinner(size = 14.dp, withBox = false)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    stringResource(R.string.pairing_wait_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    stringResource(R.string.pairing_cancel),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { cancelPairing() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (pairedBridges.isEmpty() && detected.isEmpty()) {
                                EmptyDeviceCard(
                                    title = stringResource(
                                        if (scannedOnce) {
                                            R.string.pairing_detected_empty_title
                                        } else {
                                            R.string.pairing_detected_loading_title
                                        },
                                    ),
                                    hint = if (scannedOnce) {
                                        stringResource(R.string.pairing_detected_hint)
                                    } else {
                                        null
                                    },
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
