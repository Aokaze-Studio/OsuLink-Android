/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

object WidgetBitmapCache {

    private const val DIR = "widget_bitmaps"

    private fun file(context: Context, key: String): File =
        File(context.filesDir, "$DIR/$key.png")

    fun load(context: Context, key: String): Bitmap? {
        return runCatching {
            val f = file(context, key)
            if (f.exists() && f.length() > 0) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    }

    fun save(
        context: Context,
        key: String,
        bitmap: Bitmap,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG,
        quality: Int = 100,
    ) {
        runCatching {
            val target = file(context, key)
            target.parentFile?.mkdirs()
            FileOutputStream(target).use { out ->
                bitmap.compress(format, quality, out)
            }
        }
    }

    fun prune(context: Context, prefix: String, keepKey: String? = null) {
        runCatching {
            File(context.filesDir, DIR).listFiles()
                ?.filter { it.name.startsWith(prefix) && (keepKey == null || it.name != "$keepKey.png") }
                ?.forEach { it.delete() }
        }
    }

    fun clearAll(context: Context) {
        runCatching {
            File(context.filesDir, DIR).listFiles()?.forEach { it.delete() }
        }
    }
}
