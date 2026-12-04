/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.beatmap.ui

import android.content.Context
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

internal var sharedAudioCache: SimpleCache? = null
internal fun getAudioCache(context: Context): SimpleCache {
    return sharedAudioCache ?: synchronized(Unit) {
        sharedAudioCache ?: run {
            val dir = File(context.cacheDir, "audio_preview")
            dir.mkdirs()
            val evictor = LeastRecentlyUsedCacheEvictor(10L * 1024 * 1024)
            SimpleCache(dir, evictor, StandaloneDatabaseProvider(context.applicationContext))
                .also { sharedAudioCache = it }
        }
    }
}

internal var sharedPlayer: ExoPlayer? = null
internal var preparedPreviewUrl: String? = null
internal fun getSharedPlayer(context: Context): ExoPlayer {
    return sharedPlayer ?: synchronized(Unit) {
        sharedPlayer ?: run {
            val cache = getAudioCache(context)
            val httpFactory = DefaultHttpDataSource.Factory()
                .setConnectTimeoutMs(10_000)
                .setReadTimeoutMs(10_000)
            val cacheFactory = CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
            ExoPlayer.Builder(context.applicationContext)
                .setMediaSourceFactory(
                    androidx.media3.exoplayer.source.DefaultMediaSourceFactory(cacheFactory),
                )
                .build()
                .also { sharedPlayer = it }
        }
    }
}
