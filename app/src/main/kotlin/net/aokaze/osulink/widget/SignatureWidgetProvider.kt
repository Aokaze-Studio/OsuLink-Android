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
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.isNetworkAvailable
import net.aokaze.osulink.data.local.WidgetDataStore

abstract class SignatureWidgetProvider : AppWidgetProvider() {

    private val mainHandler = Handler(Looper.getMainLooper())

    protected abstract val layoutId: Int
    protected abstract val imageViewId: Int
    protected abstract val clickRootId: Int

    protected abstract val loadingViewId: Int

    protected abstract val requestCode: Int

    protected open val placeholderRes: Int = R.drawable.widget_placeholder_signature

    protected abstract val placeholderW: Int
    protected abstract val placeholderH: Int
    protected abstract val placeholderTextSize: Float

    protected abstract val coverTargetW: Int
    protected abstract val coverTargetH: Int
    protected abstract val avatarTarget: Int

    protected abstract fun cacheKey(prefs: SharedPreferences): String

    protected fun signatureCacheKey(
        prefs: SharedPreferences,
        widget: String,
        layout: String,
    ): String {
        val mode = prefs.getString(WidgetDataStore.KEY_WIDGET_MODE, null)
            ?.takeIf { it in WidgetMode.ALL }
            ?: "std"
        val userId = prefs.getString(WidgetDataStore.KEY_USER_ID, null)
            ?.ifBlank { "x" }
            ?: "x"
        return "${widget}_v$CACHE_VERSION-${mode}_${layout}_$userId"
    }

    protected abstract fun buildData(context: Context, prefs: SharedPreferences, username: String): SignatureRenderer.Data

    protected abstract fun render(context: Context, data: SignatureRenderer.Data): Bitmap

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    fun refreshNow(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, this::class.java))
        for (appWidgetId in ids) {
            updateAppWidget(context, manager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val prefs = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)
        val username = prefs.getString(WidgetDataStore.KEY_USERNAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: WidgetStrings.get(context, R.string.widget_username_placeholder)

        val data = buildData(context, prefs, username)

        val views = RemoteViews(context.packageName, layoutId)

        if (!WidgetDataStore.isLoggedIn(prefs)) {
            views.setImageViewResource(imageViewId, placeholderRes)
            views.setViewVisibility(loadingViewId, android.view.View.GONE)
            views.setOnClickPendingIntent(clickRootId, WidgetSupport.openAppPendingIntent(context, requestCode))
            appWidgetManager.updateAppWidget(appWidgetId, views)
            return
        }

        val cacheKey = cacheKey(prefs)
        val cached = WidgetBitmapCache.load(context, cacheKey)
        views.setImageViewBitmap(imageViewId, cached ?: placeholderBitmap(context, username))
        views.setViewVisibility(
            loadingViewId,
            if (WidgetLoadingState.isLoading(prefs)) android.view.View.VISIBLE else android.view.View.GONE,
        )
        views.setOnClickPendingIntent(clickRootId, WidgetSupport.openAppPendingIntent(context, requestCode))
        appWidgetManager.updateAppWidget(appWidgetId, views)

        Thread {
            if (!isNetworkAvailable(context)) return@Thread

            val coverUrl = prefs.getString(WidgetDataStore.KEY_COVER_URL, null)
            val avatarUrl = prefs.getString(WidgetDataStore.KEY_AVATAR_URL, null)
            val cover = if (!coverUrl.isNullOrEmpty()) {
                WidgetSupport.loadScaled(coverUrl, coverTargetW, coverTargetH)
            } else null
            val avatar = if (!avatarUrl.isNullOrEmpty()) {
                WidgetSupport.loadScaled(avatarUrl, avatarTarget, avatarTarget)
            } else null

            val needsCover = !coverUrl.isNullOrEmpty()
            val needsAvatar = !avatarUrl.isNullOrEmpty()
            val missingPhoto = (needsCover && cover == null) || (needsAvatar && avatar == null)
            if (cached != null && missingPhoto) return@Thread

            val bitmap = runCatching {
                render(context, data.copy(cover = cover, avatar = avatar))
            }.getOrElse { cached ?: placeholderBitmap(context, username) }

            if (!missingPhoto) WidgetBitmapCache.save(context, cacheKey, bitmap)

            mainHandler.post {
                try {
                    val resultViews = RemoteViews(context.packageName, layoutId)
                    resultViews.setImageViewBitmap(imageViewId, bitmap)
                    resultViews.setViewVisibility(
                        loadingViewId,
                        if (WidgetLoadingState.isLoading(prefs)) android.view.View.VISIBLE else android.view.View.GONE,
                    )
                    resultViews.setOnClickPendingIntent(clickRootId, WidgetSupport.openAppPendingIntent(context, requestCode))
                    appWidgetManager.updateAppWidget(appWidgetId, resultViews)
                } catch (_: Exception) {

                }
            }
        }.start()
    }

    private companion object {

        const val CACHE_VERSION = 2
    }

    private fun placeholderBitmap(context: Context, username: String): Bitmap {
        val bmp = Bitmap.createBitmap(placeholderW, placeholderH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(22, 24, 34))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = placeholderTextSize
            textAlign = Paint.Align.CENTER
            typeface = runCatching {
                context.resources.getFont(R.font.comfortaa_bold)
            }.getOrNull() ?: Typeface.DEFAULT_BOLD
        }
        val fm = paint.fontMetrics
        canvas.drawText(
            username,
            placeholderW / 2f,
            placeholderH / 2f - (fm.top + fm.bottom) / 2f,
            paint,
        )
        return bmp
    }
}
