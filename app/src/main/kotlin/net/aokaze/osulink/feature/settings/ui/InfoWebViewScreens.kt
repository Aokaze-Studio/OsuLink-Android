/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import net.aokaze.osulink.R
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.ScreenTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    InfoWebViewScreen(
        title = stringResource(R.string.settings_license),
        iconRes = R.drawable.ic_osu_changelog,
        onBack = onBack,
        assetPath = "license.html",
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributorsScreen(onBack: () -> Unit) {
    InfoWebViewScreen(
        title = stringResource(R.string.settings_contributor),
        iconRes = R.drawable.ic_osu_git,
        onBack = onBack,
        assetPath = "contributor.html",
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataSourcesScreen(onBack: () -> Unit) {
    InfoWebViewScreen(
        title = stringResource(R.string.settings_data_source),
        iconRes = R.drawable.ic_osu_data_source,
        onBack = onBack,
        assetPath = "source.html",
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InfoWebViewScreen(
    title: String,
    @DrawableRes iconRes: Int,
    onBack: () -> Unit,
    assetPath: String,
) {
    val context = LocalContext.current

    val webView = remember(assetPath) { createWebView(context, assetPath) }

    DisposableEffect(webView) {
        webView.onResume()
        onDispose {
            webView.onPause()
            destroyWebView(webView)
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(iconRes = iconRes, title = title)
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.profile_back),
                            )
                        }
                    },
                )
                HeaderDivider()
            }
        },
    ) { innerPadding ->
        AndroidView(
            factory = { webView },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

private fun createWebView(context: Context, assetPath: String): WebView =
    WebView(context.applicationContext).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean = openExternally(context, request.url.toString())
        }
        val html = runCatching { readAssetHtml(context, assetPath) }
            .getOrElse { "<html><body></body></html>" }
        loadDataWithBaseURL(
            "file:///android_asset/",
            html,
            "text/html",
            "UTF-8",
            null,
        )
    }

private fun destroyWebView(webView: WebView) {
    runCatching {
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
    }
}

private fun readAssetHtml(context: Context, assetPath: String): String {
    val html = readAssetText(context, assetPath)
    val jsonAsset = when (assetPath) {
        "contributor.html" -> "contributor.json" to "__CONTRIBUTORS_JSON__"
        "source.html" -> "source.json" to "__SOURCES_JSON__"
        "license.html" -> "license.json" to "__LICENSES_JSON__"
        else -> return html
    }
    val json = runCatching {
        readAssetText(context, jsonAsset.first)
            .let { if (assetPath == "license.html") attachLicenseTexts(context, it) else it }
    }.getOrDefault("[]")

    return html.replace(jsonAsset.second, json.replace("<", "\\u003c"))
}

private fun readAssetText(context: Context, assetPath: String): String =
    context.assets.open(assetPath).bufferedReader().use { it.readText() }

/** Merges each product's license file from the assets license folder into its "text" field. */
private fun attachLicenseTexts(context: Context, raw: String): String {
    val products = Json.parseToJsonElement(raw).jsonArray
    val texts = products
        .mapNotNull { it.jsonObject["file"]?.jsonPrimitive?.contentOrNull }
        .distinct()
        .associateWith { runCatching { readAssetText(context, it) }.getOrDefault("") }

    return JsonArray(
        products.map { product ->
            val file = product.jsonObject["file"]?.jsonPrimitive?.contentOrNull
            JsonObject(product.jsonObject + ("text" to JsonPrimitive(texts[file] ?: "")))
        },
    ).toString()
}

private fun openExternally(context: Context, url: String): Boolean {
    if (url.startsWith("http://") || url.startsWith("https://")) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        return true
    }
    return false
}
