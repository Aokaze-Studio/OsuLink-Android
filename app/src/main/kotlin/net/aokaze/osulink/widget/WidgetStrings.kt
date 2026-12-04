/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.content.res.Resources
import net.aokaze.osulink.core.util.AppLanguage
import net.aokaze.osulink.core.util.forLanguage
import net.aokaze.osulink.core.util.systemLocaleTag

object WidgetStrings {

    fun get(context: Context, resId: Int): String {
        val resources = localizedResources(context) ?: return context.getString(resId)
        return runCatching { resources.getString(resId) }
            .getOrDefault(context.getString(resId))
    }

    fun get(context: Context, resId: Int, vararg formatArgs: Any): String {
        val resources = localizedResources(context)
            ?: return context.getString(resId, *formatArgs)
        return runCatching { resources.getString(resId, *formatArgs) }
            .getOrDefault(context.getString(resId, *formatArgs))
    }

    private fun localizedResources(context: Context): Resources? {
        AppLanguage.ensureInit(context)
        val selected = AppLanguage.tag.value
        val tag = if (selected == AppLanguage.SYSTEM) {
            systemLocaleTag(context) ?: return null
        } else {
            selected
        }
        return context.applicationContext.forLanguage(tag).resources
    }
}
