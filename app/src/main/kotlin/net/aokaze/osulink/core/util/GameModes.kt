/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

import androidx.annotation.DrawableRes
import net.aokaze.osulink.R
import net.aokaze.osulink.data.model.BeatmapDto

object GameModes {

    data class Mode(
        val key: String,
        val label: String,
        @DrawableRes val iconRes: Int,
    )

    val ALL: List<Mode> = listOf(
        Mode("osu", "osu!", R.drawable.mode_std),
        Mode("taiko", "osu!taiko", R.drawable.mode_taiko),
        Mode("fruits", "osu!catch", R.drawable.mode_catch),
        Mode("mania", "osu!mania", R.drawable.mode_mania),
    )

    fun keyOf(raw: String?): String = when (raw?.trim()?.lowercase()) {
        "taiko" -> "taiko"
        "fruits", "catch", "ctb" -> "fruits"
        "mania" -> "mania"
        else -> "osu"
    }

    fun iconRes(raw: String?): Int =
        ALL.first { it.key == keyOf(raw) }.iconRes

    fun countsOf(beatmaps: List<BeatmapDto>): Map<String, Int> =
        beatmaps.groupingBy { keyOf(it.mode) }.eachCount()
}
