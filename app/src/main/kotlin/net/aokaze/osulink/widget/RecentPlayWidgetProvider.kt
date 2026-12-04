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
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.isNetworkAvailable
import net.aokaze.osulink.data.local.WidgetDataStore

class RecentPlayWidgetProvider : AppWidgetProvider() {

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun coverKey(prefs: SharedPreferences, url: String): String {
        val userId = prefs.getString(WidgetDataStore.KEY_USER_ID, null)?.ifBlank { "x" } ?: "x"
        return "${COVER_CACHE_PREFIX}${userId}_${url.hashCode()}"
    }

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
        val prefs = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)

        val (views, state) = buildViews(context, prefs, cover = null)
        appWidgetManager.updateAppWidget(appWidgetId, views)

        if (state == RecentPlayStateStore.DATA) {
            loadCover(context, prefs, appWidgetManager, appWidgetId)
        }
    }

    internal fun buildViews(
        context: Context,
        prefs: SharedPreferences,
        cover: Bitmap?,
    ): Pair<RemoteViews, String> {
        val views = RemoteViews(context.packageName, R.layout.recent_play_widget_layout)

        val loggedIn = WidgetDataStore.isLoggedIn(prefs)
        val state = when {
            !loggedIn -> SKELETON
            WidgetLoadingState.isLoading(prefs) -> RecentPlayStateStore.LOADING
            else -> RecentPlayStateStore.getRaw(prefs)
        }
        applyState(views, state)
        views.setViewVisibility(
            R.id.recent_skeleton,
            if (state == SKELETON) android.view.View.VISIBLE else android.view.View.GONE,
        )

        views.setViewVisibility(
            R.id.recent_cover,
            if (state == RecentPlayStateStore.DATA) android.view.View.VISIBLE else android.view.View.GONE,
        )

        if (state == RecentPlayStateStore.DATA) {
            fillData(prefs, views)
            cover?.let { views.setImageViewBitmap(R.id.recent_cover, it) }
        } else if (state == RecentPlayStateStore.EMPTY) {

            views.setTextViewText(
                R.id.recent_placeholder_title,
                WidgetStrings.get(context, R.string.widget_recent_no_data_title),
            )
            views.setTextViewText(
                R.id.recent_placeholder_hint,
                WidgetStrings.get(context, R.string.widget_recent_no_data_hint),
            )

        }

        val beatmapsetId = prefs.getInt(WidgetDataStore.KEY_RECENT_BEATMAPSET_ID, -1)
        val clickIntent = if (state == RecentPlayStateStore.DATA && beatmapsetId > 0) {
            WidgetSupport.openBeatmapPendingIntent(context, 3, beatmapsetId)
        } else {
            WidgetSupport.openAppPendingIntent(context, 3, 1)
        }
        views.setOnClickPendingIntent(R.id.recent_widget_root, clickIntent)
        return views to state
    }

    private fun loadCover(
        context: Context,
        prefs: SharedPreferences,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val url = prefs.getString(WidgetDataStore.KEY_RECENT_COVER_URL, null)
            ?.takeIf { it.isNotBlank() }
            ?: return
        val key = coverKey(prefs, url)

        Thread {
            var bitmap = WidgetBitmapCache.load(context, key)
            if (bitmap == null) {

                if (!isNetworkAvailable(context)) return@Thread
                bitmap = WidgetSupport.loadScaled(url, COVER_W, COVER_H) ?: return@Thread

                WidgetBitmapCache.save(
                    context,
                    key,
                    bitmap,
                    Bitmap.CompressFormat.JPEG,
                    COVER_QUALITY,
                )

                WidgetBitmapCache.prune(context, COVER_CACHE_PREFIX, key)
            }
            val cover = WidgetSupport.roundBitmapCard(bitmap)

            mainHandler.post {
                runCatching {
                    val current = context.getSharedPreferences(
                        WidgetDataStore.PREFS_NAME,
                        Context.MODE_PRIVATE,
                    )

                    if (current.getString(WidgetDataStore.KEY_RECENT_COVER_URL, null) != url) {
                        return@runCatching
                    }
                    val (views, state) = buildViews(context, current, cover)
                    if (state == RecentPlayStateStore.DATA) {
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                }
            }
        }.start()
    }

    private fun applyState(views: RemoteViews, state: String) {
        views.setViewVisibility(
            R.id.recent_loading,
            if (state == RecentPlayStateStore.LOADING) android.view.View.VISIBLE else android.view.View.GONE,
        )
        views.setViewVisibility(
            R.id.recent_content,
            if (state == RecentPlayStateStore.DATA) android.view.View.VISIBLE else android.view.View.GONE,
        )
        views.setViewVisibility(
            R.id.recent_placeholder,
            if (state == RecentPlayStateStore.EMPTY) android.view.View.VISIBLE else android.view.View.GONE,
        )
    }

    private fun fillData(
        prefs: SharedPreferences,
        views: RemoteViews,
    ) {

        val title = prefs.getString(WidgetDataStore.KEY_RECENT_TITLE, null)
            ?.takeIf { it.isNotBlank() }
            ?: "—"
        val artist = prefs.getString(WidgetDataStore.KEY_RECENT_ARTIST, null)
            ?.takeIf { it.isNotBlank() }
            ?: ""
        views.setTextViewText(
            R.id.recent_title,
            if (artist.isBlank()) title else "$title — $artist",
        )

        val version = prefs.getString(WidgetDataStore.KEY_RECENT_VERSION, null)
            ?.takeIf { it.isNotBlank() }
            ?: ""
        val star = prefs.getString(WidgetDataStore.KEY_RECENT_STAR, null)
            ?.takeIf { it.isNotBlank() }
            ?: ""
        val pp = prefs.getString(WidgetDataStore.KEY_RECENT_PP, null)
            ?.takeIf { it.isNotBlank() }
            ?: "—"
        val acc = prefs.getString(WidgetDataStore.KEY_RECENT_ACC, null)
            ?.takeIf { it.isNotBlank() }
            ?: "—"
        val score = prefs.getString(WidgetDataStore.KEY_RECENT_SCORE, null)
            ?.takeIf { it.isNotBlank() }
            ?: "—"
        val detail = buildList {
            if (version.isNotBlank()) add(version)
            if (star.isNotBlank()) add("★$star")
            if (pp.isNotBlank()) add("${pp}pp")
            add(acc)
            add(score)
        }.joinToString("  ·  ")
        views.setTextViewText(R.id.recent_detail, detail)

        val grade = prefs.getString(WidgetDataStore.KEY_RECENT_GRADE, null)
            ?.uppercase()
            ?.takeIf { it.isNotBlank() }
            ?: ""
        val plaqueRes = when (grade) {
            "SSH", "XH" -> R.drawable.grade_ssh
            "SS", "X" -> R.drawable.grade_ss
            "SH" -> R.drawable.grade_sh
            "S" -> R.drawable.grade_s
            "A" -> R.drawable.grade_a
            "B" -> R.drawable.grade_b
            "C" -> R.drawable.grade_c
            "D" -> R.drawable.grade_d
            "F" -> R.drawable.grade_f
            else -> 0
        }
        if (plaqueRes == 0) {
            views.setViewVisibility(R.id.recent_grade_badge, android.view.View.GONE)
        } else {
            views.setViewVisibility(R.id.recent_grade_badge, android.view.View.VISIBLE)

            views.setImageViewResource(R.id.recent_grade_image, plaqueRes)
        }
    }

    companion object {

        private const val SKELETON = "skeleton"

        private const val COVER_W = 800
        private const val COVER_H = 240

        private const val COVER_CACHE_PREFIX = "recent_cover_"

        private const val COVER_QUALITY = 90
    }
}
