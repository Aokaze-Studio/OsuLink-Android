/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.runBlocking
import net.aokaze.osulink.core.theme.OsuLinkTheme
import net.aokaze.osulink.core.util.AppLanguage
import net.aokaze.osulink.core.util.forCurrentLanguage
import net.aokaze.osulink.core.util.forLanguage
import net.aokaze.osulink.data.local.WidgetDataStore
import net.aokaze.osulink.feature.settings.ui.WidgetSettingsScreen
import net.aokaze.osulink.widget.PpWidgetProvider
import net.aokaze.osulink.widget.ProfileLargeWidgetProvider
import net.aokaze.osulink.widget.RecentPlayWidgetProvider
import net.aokaze.osulink.widget.StatsWidgetProvider
import net.aokaze.osulink.widget.WidgetKind
import net.aokaze.osulink.widget.WidgetMode

class WidgetSettingsActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.forCurrentLanguage())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WidgetDataStore.updateAllWidgets(this)

        val kind = when (configuredProviderClassName()) {
            ProfileLargeWidgetProvider::class.java.name -> WidgetKind.PROFILE_LARGE
            StatsWidgetProvider::class.java.name -> WidgetKind.STATS
            PpWidgetProvider::class.java.name -> WidgetKind.PP
            RecentPlayWidgetProvider::class.java.name -> WidgetKind.RECENT
            else -> WidgetKind.PROFILE_LARGE
        }

        setContent {
            val context = LocalContext.current
            val languageTag by AppLanguage.tag.collectAsState()
            val localizedContext = remember(languageTag) { context.forLanguage(languageTag) }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                OsuLinkTheme {
                    WidgetSettingsScreen(
                        kind = kind,
                        initialMode = WidgetDataStore.getWidgetMode(context),
                        initialLayout = WidgetDataStore.getWidgetLayout(context),
                        onModeChange = { mode ->

                            WidgetDataStore.setWidgetMode(context, mode)

                            fetchWidgetModeStats(mode)
                        },
                        onLayoutChange = { layout ->
                            WidgetDataStore.setWidgetLayout(context, layout)
                        },
                        onBack = { finishWidgetEdit() },
                    )
                }
            }
        }
    }

    private fun configuredProviderClassName(): String? {
        val widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return null
        return runCatching {
            AppWidgetManager.getInstance(this).getAppWidgetInfo(widgetId)?.provider?.className
        }.getOrNull()
    }

    private fun fetchWidgetModeStats(mode: String) {
        val container = (application as OsuLinkApp).container
        val userId = container.tokenStore.savedUserId?.toIntOrNull() ?: return
        Thread {
            runBlocking {
                runCatching {
                    val modeUser = container.authRepository.getUserByMode(userId, WidgetMode.apiMode(mode))

                    val base = if (mode == "std") {
                        modeUser
                    } else {
                        container.authRepository.getUserByMode(userId, "osu")
                    }
                    WidgetDataStore.updateWithUser(applicationContext, base.copy(statistics = modeUser.statistics))
                }
            }
        }.start()
    }

    private fun finishWidgetEdit() {

        val widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching {
                setResult(
                    RESULT_OK,
                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId),
                )
            }
        }

        finish()
    }
}
