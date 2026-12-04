/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.content.SharedPreferences
import net.aokaze.osulink.data.local.WidgetDataStore

object WidgetLoadingState {

    private const val KEY_LOADING = "widget_loading"
    private const val KEY_LOADING_AT = "widget_loading_at"

    const val MAX_AGE_MS = 3 * 60 * 1000L

    fun set(context: Context, loading: Boolean) {
        val editor = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_LOADING, loading)
        if (loading) editor.putLong(KEY_LOADING_AT, System.currentTimeMillis())
        editor.apply()
    }

    fun isLoading(prefs: SharedPreferences): Boolean {
        if (!prefs.getBoolean(KEY_LOADING, false)) return false
        val since = prefs.getLong(KEY_LOADING_AT, 0L)
        return System.currentTimeMillis() - since <= MAX_AGE_MS
    }
}
