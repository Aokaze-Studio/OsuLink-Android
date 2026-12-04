/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.medal

import android.content.Context
import android.os.Process
import androidx.compose.ui.graphics.ImageBitmap
import net.aokaze.osulink.core.image.PngBitmapLoader
import net.aokaze.osulink.core.image.PngSource

object MedalAssets {

    private val loader = PngBitmapLoader(64 * 1024 * 1024)
    private const val MAX_DIMENSION = 256

    fun preloadAll(context: Context, paths: Collection<String>) {
        Thread {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
            for (path in paths) {
                get(context, path)
            }
        }.start()
    }

    fun peek(path: String): ImageBitmap? = loader.peek(path)
    fun get(context: Context, path: String): ImageBitmap? =
        loader.get(
            context = context,
            key = path,
            source = PngSource.Asset(path),
            maxDimension = MAX_DIMENSION,
        )
}
