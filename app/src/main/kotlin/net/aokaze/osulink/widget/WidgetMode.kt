/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

object WidgetMode {

    val ALL: List<String> = listOf("std", "catch", "taiko", "mania")

    fun displayName(mode: String): String = when (mode) {
        "catch" -> "osu!catch"
        "mania" -> "osu!mania"
        "taiko" -> "osu!taiko"
        else -> "osu!"
    }

    fun apiMode(mode: String): String = when (mode) {
        "catch" -> "fruits"
        "mania" -> "mania"
        "taiko" -> "taiko"
        else -> "osu"
    }
}
