/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.content.SharedPreferences
import net.aokaze.osulink.data.local.WidgetDataStore

object RecentPlayStateStore {

    private const val KEY_STATE = "widget_recent_state"
    private const val KEY_STATE_AT = "widget_recent_state_at"

    const val LOADING = "loading"
    const val DATA = "data"
    const val EMPTY = "empty"

    fun set(context: Context, state: String) {
        val editor = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATE, state)
        if (state == LOADING) editor.putLong(KEY_STATE_AT, System.currentTimeMillis())
        editor.apply()
        WidgetDataStore.updateAllWidgets(context)
    }

    fun get(context: Context): String =
        getRaw(
            context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE),
        )

    fun getRaw(prefs: SharedPreferences): String {
        val stored = prefs.getString(KEY_STATE, null)
        if (stored == DATA || stored == EMPTY) return stored
        if (stored == LOADING) {

            val since = prefs.getLong(KEY_STATE_AT, 0L)
            if (System.currentTimeMillis() - since <= WidgetLoadingState.MAX_AGE_MS) return LOADING
        }
        return if (prefs.getBoolean(WidgetDataStore.KEY_RECENT_HAS_DATA, false)) DATA else EMPTY
    }
}
