/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.ImageDecoderDecoder
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.AppLanguage
import net.aokaze.osulink.data.medal.MedalService
import net.aokaze.osulink.di.AppContainer
import net.aokaze.osulink.widget.WidgetRefreshWorker

class OsuLinkApp : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .components {
                add(ImageDecoderDecoder.Factory())
            }

            .crossfade(350)
            .build()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        container.bridgeRepository.startMonitoring()

        OsuColors.init(this)

        MedalService.init(this)

        net.aokaze.osulink.data.local.BookmarkStore.init(this)

        AppLanguage.init(this)

        WidgetRefreshWorker.schedule(this)

        net.aokaze.osulink.data.local.WidgetDataStore.updateAllWidgets(this)
    }
}
