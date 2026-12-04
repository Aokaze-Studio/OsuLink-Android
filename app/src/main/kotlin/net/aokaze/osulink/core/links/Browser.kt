/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.links

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.toArgb

fun openInCustomTab(
    context: Context,
    colorScheme: ColorScheme,
    url: String,
) {
    val target = normalizeUrl(url) ?: return
    val builder = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .setToolbarColor(colorScheme.surfaceContainerHighest.toArgb())
        .setDefaultColorSchemeParams(
            CustomTabColorSchemeParams.Builder()
                .setToolbarColor(colorScheme.surfaceContainerHighest.toArgb())
                .setSecondaryToolbarColor(colorScheme.surface.toArgb())
                .build(),
        )
    runCatching {
        builder.build().launchUrl(context, Uri.parse(target))
    }.onFailure {
        openInCustomTab(context, target)
    }
}

fun openInCustomTab(context: Context, url: String) {
    val target = normalizeUrl(url) ?: return
    try {
        val intent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
        intent.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.launchUrl(context, Uri.parse(target))
    } catch (e: Exception) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(target))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

private fun normalizeUrl(url: String): String? {
    val t = url.trim()
    if (t.isEmpty()) return null
    return when {
        t.startsWith("//") -> "https:$t"
        Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://").containsMatchIn(t) -> t
        else -> "https://$t"
    }
}
