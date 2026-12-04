/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import net.aokaze.osulink.data.local.WidgetDataStore

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        WidgetLoadingState.set(context, true)
        RecentPlayStateStore.set(context, RecentPlayStateStore.LOADING)
        WidgetDataStore.updateAllWidgets(context)
        WidgetRefreshWorker.runOnceNow(context)
        WidgetRefreshWorker.scheduleLoadingReset(context)
    }
}
