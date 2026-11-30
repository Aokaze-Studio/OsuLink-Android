/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.findActivity
import net.aokaze.osulink.data.local.ConsentStore

@Composable
fun AffiliationNoticeDialog() {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(ConsentStore.shouldShowNotice(context)) }
    var dontShowAgain by rememberSaveable { mutableStateOf(false) }

    if (!visible) return

    ConfirmDialog(
        title = stringResource(R.string.agreement_title),
        text = stringResource(R.string.agreement_body),
        confirmLabel = stringResource(R.string.agreement_accept),
        dismissLabel = stringResource(R.string.agreement_decline),
        confirmColor = MaterialTheme.colorScheme.primary,
        confirmContentColor = MaterialTheme.colorScheme.onPrimary,
        dismissOnClickOutside = false,
        dismissOnBackPress = false,
        onConfirm = {
            if (dontShowAgain) ConsentStore.acknowledgeNotice(context)
            visible = false
        },
        onDismiss = {
            if (dontShowAgain) ConsentStore.acknowledgeNotice(context)
            visible = false
            context.findActivity()?.finish()
        },
        extraContent = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.agreement_dont_show_again),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = dontShowAgain,
                    onCheckedChange = { dontShowAgain = it },
                )
            }
        },
    )
}
