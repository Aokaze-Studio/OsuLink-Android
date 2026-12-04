/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.UpdateFeatures

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import net.aokaze.osulink.ui.components.ConfirmDialog

private const val UPDATE_TITLE = "Versi baru tersedia"
private const val UPDATE_NOT_NOW = "Nanti"
private const val UPDATE_UPDATE = "Unduh"

private fun updateMessage(version: String): String =
    "Versi $version sudah tersedia. Unduh pembaruan sekarang?"

@Composable
fun UpdatePopup(
    versionName: String,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmDialog(
        title = UPDATE_TITLE,
        text = updateMessage(versionName),
        confirmLabel = UPDATE_UPDATE,
        dismissLabel = UPDATE_NOT_NOW,
        confirmColor = MaterialTheme.colorScheme.primary,
        confirmContentColor = MaterialTheme.colorScheme.onPrimary,
        onConfirm = onUpdate,
        onDismiss = onDismiss,
    )
}
