/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Bitmap.Config
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import java.net.URL
import net.aokaze.osulink.MainActivity

object WidgetSupport {

    fun openAppPendingIntent(context: Context, requestCode: Int, targetPage: Int = -1): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)

        intent.removeExtra("osu_open_beatmap")
        if (targetPage >= 0) intent.putExtra("osu_open_page", targetPage)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun openBeatmapPendingIntent(
        context: Context,
        requestCode: Int,
        beatmapsetId: Int,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        intent.removeExtra("osu_open_page")
        intent.putExtra("osu_open_beatmap", beatmapsetId)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun loadCoverRounded(url: String, targetW: Int, targetH: Int): Bitmap? {
        val raw = loadScaled(url, targetW, targetH) ?: return null
        return roundBitmapCard(raw)
    }

    fun loadScaled(url: String, targetW: Int, targetH: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            URL(url).openStream().use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= targetW && bounds.outHeight / (sample * 2) >= targetH) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            URL(url).openStream().use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (_: Exception) {
            null
        }
    }

    fun roundBitmapCard(bmp: Bitmap): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val path = android.graphics.Path()
        val radius = w * 0.024f
        path.addRoundRect(android.graphics.RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, android.graphics.Path.Direction.CW)
        val pathPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
        }
        val bitmapPaint = Paint().apply {
            isAntiAlias = true
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        c.drawPath(path, pathPaint)
        c.drawBitmap(bmp, 0f, 0f, bitmapPaint)
        return out
    }
}
