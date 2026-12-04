/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.navigation

import android.net.Uri

object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val BEATMAP_DETAIL = "beatmap"
    const val LICENSES = "settings/licenses"
    const val CONTRIBUTORS = "settings/contributors"
    const val DATA_SOURCES = "settings/data-sources"
    const val BANCHO_STATUS = "settings/bancho-status"
    const val LANGUAGE_PICKER = "settings/language"
    const val SAVED_MAPS = "saved-maps"
    const val PAIRING = "pairing"
    const val SKIN_DETAIL = "skin"
    const val RAIL_DETAIL = "discover"

    const val PROFILE_ARG = "userId"
    const val BEATMAP_ARG = "beatmapsetId"
    const val SKIN_ARG = "slug"
    const val RAIL_ARG = "rail"

    fun profile(userId: Int): String = "$PROFILE/$userId"
    fun beatmapDetail(beatmapsetId: Int): String = "$BEATMAP_DETAIL/$beatmapsetId"
    fun skinDetail(slug: String): String = "$SKIN_DETAIL/${Uri.encode(slug)}"
    fun railDetail(rail: String): String = "$RAIL_DETAIL/$rail"
    fun profilePattern(): String = "$PROFILE/{$PROFILE_ARG}"
    fun beatmapPattern(): String = "$BEATMAP_DETAIL/{$BEATMAP_ARG}"
    fun skinPattern(): String = "$SKIN_DETAIL/{$SKIN_ARG}"
    fun railPattern(): String = "$RAIL_DETAIL/{$RAIL_ARG}"
}
