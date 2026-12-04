/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import kotlin.math.roundToInt
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.isNetworkAvailable
import net.aokaze.osulink.data.local.WidgetDataStore

class StatsWidgetProvider : AppWidgetProvider() {

    private val mainHandler = Handler(Looper.getMainLooper())

    fun refreshNow(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, this::class.java))
        for (appWidgetId in ids) {
            updateAppWidget(context, manager, appWidgetId)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val views = RemoteViews(context.packageName, R.layout.stats_widget_layout)
        val prefs = context.getSharedPreferences(
            WidgetDataStore.PREFS_NAME,
            Context.MODE_PRIVATE,
        )

        if (!WidgetDataStore.isLoggedIn(prefs)) {
            views.setImageViewResource(R.id.stats_image, R.drawable.widget_placeholder_stats)
            views.setViewVisibility(R.id.stats_loading, android.view.View.GONE)
            views.setOnClickPendingIntent(
                R.id.stats_widget_root,
                WidgetSupport.openAppPendingIntent(context, 1),
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val coverUrl = prefs.getString(WidgetDataStore.KEY_COVER_URL, null)
            ?.takeIf { it.isNotBlank() }
        val coverKey = coverUrl?.let { coverCacheKey(it) }
        val cover = coverKey?.let { WidgetBitmapCache.load(context, it) }

        views.setImageViewBitmap(
            R.id.stats_image,
            StatsRenderer.render(context, readData(context, prefs), cover),
        )
        views.setViewVisibility(
            R.id.stats_loading,
            if (WidgetLoadingState.isLoading(prefs)) android.view.View.VISIBLE else android.view.View.GONE,
        )
        views.setOnClickPendingIntent(
            R.id.stats_widget_root,
            WidgetSupport.openAppPendingIntent(context, 1),
        )
        appWidgetManager.updateAppWidget(appWidgetId, views)

        if (coverUrl != null && coverKey != null && cover == null) {
            fetchCover(context, appWidgetManager, appWidgetId, prefs, coverUrl, coverKey)
        }
    }

    internal fun readData(context: Context, prefs: SharedPreferences): StatsRenderer.Data {
        val globalRank = prefs.getString(WidgetDataStore.KEY_GLOBAL_RANK, null)
            ?.takeIf { it.isNotBlank() }
            ?: WidgetStrings.get(context, R.string.widget_rank_na)
        val countryRank = prefs.getString(WidgetDataStore.KEY_COUNTRY_RANK, null)
            ?.takeIf { it.isNotBlank() }
            ?: WidgetStrings.get(context, R.string.widget_rank_na)
        val level = prefs.getInt(WidgetDataStore.KEY_LEVEL, 0)
        val progress = prefs.getFloat(WidgetDataStore.KEY_LEVEL_PROGRESS, 0f)
            .coerceIn(0f, 1f)
        val progressPercent = (progress * 100).roundToInt()

        return StatsRenderer.Data(
            globalRank = globalRank,
            countryRank = countryRank,
            level = WidgetStrings.get(context, R.string.widget_level_value, level),
            percent = "$progressPercent%",
            progress = progressPercent,
        )
    }

    private fun fetchCover(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        prefs: SharedPreferences,
        coverUrl: String,
        coverKey: String,
    ) {
        Thread {
            if (!isNetworkAvailable(context)) return@Thread
            val cover = WidgetSupport.loadScaled(coverUrl, COVER_TARGET_W, COVER_TARGET_H)
                ?: return@Thread
            if (!WidgetDataStore.isLoggedIn(prefs)) return@Thread
            WidgetBitmapCache.save(context, coverKey, cover, Bitmap.CompressFormat.JPEG, 85)

            mainHandler.post {

                if (!WidgetDataStore.isLoggedIn(prefs)) return@post
                if (prefs.getString(WidgetDataStore.KEY_COVER_URL, null) != coverUrl) return@post
                val coverViews = RemoteViews(context.packageName, R.layout.stats_widget_layout)
                coverViews.setImageViewBitmap(
                    R.id.stats_image,
                    StatsRenderer.render(context, readData(context, prefs), cover),
                )
                runCatching {
                    appWidgetManager.partiallyUpdateAppWidget(appWidgetId, coverViews)
                }
            }
        }.start()
    }

    private fun coverCacheKey(url: String): String = "stats_cover_${url.hashCode()}"

    private companion object {
        const val COVER_TARGET_W = 800
        const val COVER_TARGET_H = 400
    }
}
