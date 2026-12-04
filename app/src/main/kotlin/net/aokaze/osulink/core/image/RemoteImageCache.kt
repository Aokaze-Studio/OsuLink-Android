/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.image

import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap

object RemoteImageCache {

    private const val MAX_ENTRIES = 96

    private val cache = LruCache<String, ImageBitmap>(MAX_ENTRIES)

    fun peek(url: String?): ImageBitmap? =
        url?.takeIf { it.isNotBlank() }?.let { cache.get(it) }

    fun put(url: String?, bitmap: ImageBitmap?) {
        val key = url?.takeIf { it.isNotBlank() } ?: return
        val value = bitmap ?: return
        cache.put(key, value)
    }
}
