/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.BuildConfig
import net.aokaze.osulink.R
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.SectionLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenLicenses: () -> Unit,
    onOpenContributors: () -> Unit,
    onOpenDataSources: () -> Unit = {},
    onOpenBanchoStatus: () -> Unit = {},
    onOpenLanguagePicker: () -> Unit = {},
    onOpenPairing: () -> Unit = {},
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_settings,
                            title = stringResource(R.string.nav_settings),
                        )
                    },
                )
                HeaderDivider()
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, bottom = 80.dp),
        ) {
            Spacer(Modifier.height(24.dp))

            SectionLabel(stringResource(R.string.settings_system_section))
            Spacer(Modifier.height(8.dp))

            AboutItem(
                icon = Icons.Rounded.Language,
                title = stringResource(R.string.settings_language),
                subtitle = stringResource(R.string.settings_language_desc),
                onClick = {
                    if (!openSystemAppLocalePicker(context)) {
                        onOpenLanguagePicker()
                    }
                },
                showTriangles = false,
            )

            Spacer(Modifier.height(24.dp))

            SectionLabel(stringResource(R.string.settings_pairing_section))
            Spacer(Modifier.height(8.dp))

            AboutItem(
                icon = ImageVector.vectorResource(R.drawable.ic_osulink),
                title = stringResource(R.string.settings_pairing_title),

                subtitle = stringResource(R.string.settings_pairing_desc),
                onClick = onOpenPairing,
                showTriangles = false,
            )

            Spacer(Modifier.height(24.dp))

            SectionLabel(stringResource(R.string.settings_about_section))
            Spacer(Modifier.height(8.dp))

            AboutItem(
                icon = Icons.Rounded.Code,
                title = stringResource(R.string.settings_source_code),
                subtitle = stringResource(R.string.settings_source_code_desc),
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(Links.githubRepository)),
                        )
                    }
                },
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = Icons.Rounded.Storage,
                title = stringResource(R.string.settings_data_source),
                subtitle = stringResource(R.string.settings_data_source_desc),
                onClick = onOpenDataSources,
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = Icons.Rounded.Verified,
                title = stringResource(R.string.settings_license),
                subtitle = stringResource(R.string.settings_license_desc),
                onClick = onOpenLicenses,
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = Icons.Rounded.People,
                title = stringResource(R.string.settings_contributor),
                subtitle = stringResource(R.string.settings_contributor_desc),
                onClick = onOpenContributors,
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            var showVersionDialog by remember { mutableStateOf(false) }
            AboutItem(
                icon = Icons.Rounded.Dns,
                title = stringResource(R.string.settings_bancho_status),
                subtitle = stringResource(R.string.settings_bancho_status_desc),
                onClick = onOpenBanchoStatus,
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = ImageVector.vectorResource(R.drawable.ic_discord),
                title = stringResource(R.string.settings_join_discord),
                subtitle = stringResource(R.string.settings_join_discord_desc),
                onClick = { openExternalLink(context, Links.discordInvite) },
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = ImageVector.vectorResource(R.drawable.ic_telegram),
                title = stringResource(R.string.settings_join_telegram),
                subtitle = stringResource(R.string.settings_join_telegram_desc),
                onClick = { openExternalLink(context, Links.telegramGroup) },
                showTriangles = false,
            )
            Spacer(Modifier.height(10.dp))

            AboutItem(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.settings_version, "${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}"),
                subtitle = stringResource(R.string.app_name),
                onClick = { showVersionDialog = true },
                showTriangles = false,
            )

            Spacer(Modifier.height(28.dp))

            if (showVersionDialog) {
                VersionInfoDialog(
                    version = "${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}",
                    onDismiss = { showVersionDialog = false },
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun openExternalLink(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun openSystemAppLocalePicker(context: android.content.Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    val intents = listOf(
        Intent().apply {
            component = ComponentName(
                "com.android.settings",
                "com.android.settings.localpicker.AppLocalePickerActivity",
            )
            data = Uri.parse("package:${context.packageName}")
            putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
        },
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        },
    )
    for (intent in intents) {
        try {
            context.startActivity(intent)
            return true
        } catch (_: Exception) {

        }
    }
    return false
}
