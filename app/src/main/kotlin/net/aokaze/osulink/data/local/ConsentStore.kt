/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.local

import android.content.Context

object ConsentStore {

    private const val PREFS_NAME = "osulink_consent"
    private const val KEY_NOTICE_ACKNOWLEDGED = "affiliation_notice_acknowledged"

    fun shouldShowNotice(context: Context): Boolean =
        !prefs(context).getBoolean(KEY_NOTICE_ACKNOWLEDGED, false)

    fun acknowledgeNotice(context: Context) {
        prefs(context).edit().putBoolean(KEY_NOTICE_ACKNOWLEDGED, true).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
