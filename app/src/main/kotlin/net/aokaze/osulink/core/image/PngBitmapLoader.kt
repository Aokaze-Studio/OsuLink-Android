/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.SystemClock
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

sealed interface PngSource {
    data class Res(@DrawableRes val id: Int) : PngSource
    data class Asset(val path: String) : PngSource
}

class PngBitmapLoader(
    maxBytes: Int,
    private val retryDelayMs: Long = 5_000L,
) {

    private val cache = object : LruCache<String, ImageBitmap>(maxBytes) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            value.width * value.height * 4
    }

    private val failedAt = ConcurrentHashMap<String, Long>()

    fun peek(key: String): ImageBitmap? = cache.get(key)

    fun get(
        context: Context,
        key: String,
        source: PngSource,
        maxDimension: Int = 0,
        exactWidth: Int = 0,
        exactHeight: Int = 0,
    ): ImageBitmap? {
        cache.get(key)?.let { return it }

        val lastFailure = failedAt[key]
        if (lastFailure != null && SystemClock.elapsedRealtime() - lastFailure < retryDelayMs) {
            return null
        }

        val bitmap = decode(context, source, maxDimension, exactWidth, exactHeight)
        if (bitmap != null) {
            cache.put(key, bitmap)
            failedAt.remove(key)
        } else {
            failedAt[key] = SystemClock.elapsedRealtime()
        }
        return bitmap
    }

    fun clear() {
        cache.evictAll()
        failedAt.clear()
    }

    private fun decode(
        context: Context,
        source: PngSource,
        maxDimension: Int,
        exactWidth: Int,
        exactHeight: Int,
    ): ImageBitmap? {
        return try {
            if (exactWidth > 0 && exactHeight > 0) {
                val options = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val original = decodeSource(context, source, options) ?: return null
                val scaled = if (original.width == exactWidth && original.height == exactHeight) {
                    original
                } else {
                    Bitmap.createScaledBitmap(original, exactWidth, exactHeight, true).also {
                        if (it !== original) original.recycle()
                    }
                }
                scaled.asImageBitmap()
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                decodeSource(context, source, bounds)

                var sample = 1
                if (maxDimension > 0) {
                    val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                    while (maxSide / (sample * 2) >= maxDimension) sample *= 2
                }

                val options = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                decodeSource(context, source, options)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeSource(
        context: Context,
        source: PngSource,
        options: BitmapFactory.Options,
    ): Bitmap? = when (source) {
        is PngSource.Res -> BitmapFactory.decodeResource(context.resources, source.id, options)
        is PngSource.Asset -> context.assets.open(source.path).use {
            BitmapFactory.decodeStream(it, null, options)
        }
    }
}
