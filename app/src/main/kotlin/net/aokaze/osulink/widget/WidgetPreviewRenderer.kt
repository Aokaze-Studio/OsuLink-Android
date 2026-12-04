/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import net.aokaze.osulink.R
import net.aokaze.osulink.data.local.WidgetDataStore

object WidgetPreviewRenderer {

    fun render(context: Context, kind: WidgetKind, mode: String, layout: String): Bitmap? = runCatching {
        val prefs = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)
        val username = prefs.getString(WidgetDataStore.KEY_USERNAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: WidgetStrings.get(context, R.string.widget_username_placeholder)

        when (kind) {
            WidgetKind.STATS -> StatsRenderer.render(
                context = context,
                data = StatsWidgetProvider().readData(context, prefs),
                cover = cover(prefs, COVER_W, COVER_H),
            )
            WidgetKind.PP -> SignatureRenderer.renderMini(
                context,
                SignatureDataMapper.ppData(context, prefs, username, mode).withImages(prefs),
            )
            WidgetKind.PROFILE_LARGE -> SignatureRenderer.render(
                context,
                SignatureDataMapper.largeData(context, prefs, username, mode, layout)
                    .withImages(prefs),
            )
            WidgetKind.RECENT -> recent(context, prefs)
        }
    }.getOrNull()

    private fun recent(context: Context, prefs: SharedPreferences): Bitmap {
        val cover = prefs.getString(WidgetDataStore.KEY_RECENT_COVER_URL, null)
            ?.takeIf { it.isNotBlank() }
            ?.let { WidgetSupport.loadScaled(it, COVER_W, COVER_H) }
            ?.let(WidgetSupport::roundBitmapCard)
        val views = RecentPlayWidgetProvider().buildViews(context, prefs, cover).first

        val density = context.resources.displayMetrics.density
        val width = (RECENT_VIEW_W * density).toInt()
        val height = (RECENT_VIEW_H * density).toInt()
        val view = views.apply(context, FrameLayout(context))
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, width, height)

        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(out))
        return out
    }

    private fun SignatureRenderer.Data.withImages(
        prefs: SharedPreferences,
    ): SignatureRenderer.Data {
        val coverUrl = prefs.getString(WidgetDataStore.KEY_COVER_URL, null)
            ?.takeIf { it.isNotBlank() }
        val avatarUrl = prefs.getString(WidgetDataStore.KEY_AVATAR_URL, null)
            ?.takeIf { it.isNotBlank() }
        return copy(
            cover = coverUrl?.let { WidgetSupport.loadScaled(it, SignatureRenderer.OUT_W, COVER_H) },
            avatar = avatarUrl?.let { WidgetSupport.loadScaled(it, AVATAR_SIZE, AVATAR_SIZE) },
        )
    }

    private fun cover(
        prefs: SharedPreferences,
        width: Int,
        height: Int,
    ): Bitmap? = prefs.getString(WidgetDataStore.KEY_COVER_URL, null)
        ?.takeIf { it.isNotBlank() }
        ?.let { WidgetSupport.loadScaled(it, width, height) }

    private const val RECENT_VIEW_W = 250f
    private const val RECENT_VIEW_H = 60f
    private const val COVER_W = 800
    private const val COVER_H = 240
    private const val AVATAR_SIZE = 200
}
