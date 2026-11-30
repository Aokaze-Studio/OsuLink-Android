/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.pairing.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.data.bridge.DiscoveredBridge
import net.aokaze.osulink.data.bridge.PairedBridge
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.trianglesLine

@Composable
internal fun BridgeConnectButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val greyed = loading || !enabled
    Surface(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        color = if (greyed) colorScheme.onSurface.copy(alpha = 0.12f) else colorScheme.primary,
        contentColor = if (greyed) {
            colorScheme.onSurface.copy(alpha = 0.38f)
        } else {
            colorScheme.onPrimary
        },
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .trianglesLine(scaleAdjust = 0.6f)
                .widthIn(min = if (loading) 48.dp else 112.dp)
                .heightIn(min = 44.dp)
                .padding(horizontal = 18.dp, vertical = 8.dp),
        ) {
            if (loading) {

                OsuSpinner(size = 20.dp)
            } else {
                Text(
                    label,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun DetectedBridgeCard(
    bridge: DiscoveredBridge,
    loading: Boolean,
    enabled: Boolean,
    onConnect: () -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DeviceIcon(os = bridge.os)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bridge.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(
                        if (loading) R.string.pairing_waiting else R.string.pairing_detected_ready,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (loading) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        osuPink(context)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (bridge.version.isNotBlank()) {
                    Text(
                        "ver. ${bridge.version}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            BridgeConnectButton(
                label = stringResource(R.string.pairing_connect),
                loading = loading,
                enabled = enabled,
                onClick = onConnect,
            )
            if (loading && onCancel != null) {
                Spacer(Modifier.width(4.dp))
                Text(
                    stringResource(R.string.pairing_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = osuPink(context),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCancel() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
internal fun SavedBridgeCard(
    bridge: PairedBridge,
    active: Boolean,
    online: Boolean?,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val accent = osuPink(context)
    val statusColor = when {
        active && online == true -> accent
        active && online == false -> colorScheme.error
        active -> colorScheme.onSurfaceVariant
        online == true -> colorScheme.primary
        else -> colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (active) {
            accent.copy(alpha = 0.10f)
        } else {
            colorScheme.surfaceVariant.copy(alpha = 0.4f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !active, onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DeviceIcon(os = bridge.os)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    bridge.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!active) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        stringResource(
                            when {
                                active && online == true -> R.string.pairing_active_connected
                                active && online == false -> R.string.pairing_active_not_connected
                                active -> R.string.pairing_active
                                online == true -> R.string.pairing_tap_to_use
                                else -> R.string.pairing_offline
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) accent else colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (bridge.version.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "ver. ${bridge.version}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onRemove) {
                Text(
                    stringResource(R.string.pairing_remove),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DeviceIcon(os: String = "") {
    val isWindows = os.contains("windows", ignoreCase = true)
    val isLinux = os.contains("linux", ignoreCase = true)
    val iconRes = when {
        isWindows -> R.drawable.windows11
        isLinux -> R.drawable.tux
        else -> null
    }
    Surface(
        shape = CircleShape,
        color = Color.White,
        modifier = Modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            } else {
                Icon(
                    Icons.Rounded.Devices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
