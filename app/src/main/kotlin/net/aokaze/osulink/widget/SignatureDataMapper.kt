/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale
import net.aokaze.osulink.R
import net.aokaze.osulink.core.util.accuracyPercent
import net.aokaze.osulink.core.util.formatNumberGrouped
import net.aokaze.osulink.core.util.formatPlaytimeSig
import net.aokaze.osulink.data.local.WidgetDataStore
import net.aokaze.osulink.data.model.UserDto

object SignatureDataMapper {

    fun ppData(
        context: Context,
        prefs: SharedPreferences,
        username: String,
        mode: String? = null,
    ): SignatureRenderer.Data {
        val zero = WidgetStrings.get(context, R.string.widget_zero)
        val na = WidgetStrings.get(context, R.string.widget_rank_na)
        return SignatureRenderer.Data(
            username = username,
            playmode = mode ?: storedMode(prefs),
            countryCode = prefs.getString(WidgetDataStore.KEY_COUNTRY_CODE, null).orEmpty(),
            countryName = "",
            level = prefs.getInt(WidgetDataStore.KEY_LEVEL, 0),
            levelProgressPercent = 0,
            pp = prefs.getString(WidgetDataStore.KEY_PP, null) ?: zero,
            medals = "",
            playtime = "",
            globalRank = prefs.getString(WidgetDataStore.KEY_GLOBAL_RANK, null)
                ?.takeIf { it.isNotBlank() } ?: na,
            countryRank = prefs.getString(WidgetDataStore.KEY_COUNTRY_RANK, null)
                ?.takeIf { it.isNotBlank() } ?: na,
            rankedScore = "",
            playCount = prefs.getString(WidgetDataStore.KEY_PLAY_COUNT, null) ?: zero,
            totalScore = "",
            totalHits = "",
            replays = "",
            acc = prefs.getString(WidgetDataStore.KEY_ACCURACY, null) ?: zero,
            maxCombo = "",
            bp = "",
            firstPlace = "",
            gradeSsh = 0,
            gradeSs = 0,
            gradeSh = 0,
            gradeS = 0,
            gradeA = 0,
            profileColour = prefs.getString(WidgetDataStore.KEY_PROFILE_COLOUR, null),
            layout = "mini",
        )
    }

    fun largeData(
        context: Context,
        prefs: SharedPreferences,
        username: String,
        mode: String? = null,
        layout: String? = null,
    ): SignatureRenderer.Data {
        val zero = WidgetStrings.get(context, R.string.widget_zero)
        val na = WidgetStrings.get(context, R.string.widget_rank_na)
        return SignatureRenderer.Data(
            username = username,
            playmode = mode ?: storedMode(prefs),
            countryCode = prefs.getString(WidgetDataStore.KEY_COUNTRY_CODE, null).orEmpty(),
            countryName = prefs.getString(WidgetDataStore.KEY_COUNTRY_NAME, null).orEmpty(),
            level = prefs.getInt(WidgetDataStore.KEY_LEVEL, 0),
            levelProgressPercent = (
                prefs.getFloat(WidgetDataStore.KEY_LEVEL_PROGRESS, 0f).coerceIn(0f, 1f) * 100
                ).toInt(),
            pp = prefs.getString(WidgetDataStore.KEY_PP, null) ?: zero,
            medals = prefs.getString(WidgetDataStore.KEY_MEDALS_COUNT, null) ?: zero,
            playtime = prefs.getString(WidgetDataStore.KEY_PLAYTIME_SIG, null)
                ?.takeIf { it.isNotBlank() } ?: "0h 0m",
            globalRank = prefs.getString(WidgetDataStore.KEY_GLOBAL_RANK, null)
                ?.takeIf { it.isNotBlank() } ?: na,
            countryRank = prefs.getString(WidgetDataStore.KEY_COUNTRY_RANK, null)
                ?.takeIf { it.isNotBlank() } ?: na,
            rankedScore = prefs.getString(WidgetDataStore.KEY_RANKED_SCORE, null) ?: zero,
            playCount = prefs.getString(WidgetDataStore.KEY_PLAY_COUNT, null) ?: zero,
            totalScore = prefs.getString(WidgetDataStore.KEY_TOTAL_SCORE, null) ?: zero,
            totalHits = prefs.getString(WidgetDataStore.KEY_TOTAL_HITS, null) ?: zero,
            replays = prefs.getString(WidgetDataStore.KEY_REPLAYS, null) ?: zero,
            acc = prefs.getString(WidgetDataStore.KEY_ACCURACY, null) ?: zero,
            maxCombo = prefs.getString(WidgetDataStore.KEY_MAX_COMBO, null) ?: zero,
            bp = prefs.getString(WidgetDataStore.KEY_BP, null) ?: "-",
            firstPlace = prefs.getString(WidgetDataStore.KEY_FIRST_PLACE, null) ?: "-",
            gradeSsh = prefs.getInt(WidgetDataStore.KEY_GRADE_SSH, 0),
            gradeSs = prefs.getInt(WidgetDataStore.KEY_GRADE_SS_RAW, 0),
            gradeSh = prefs.getInt(WidgetDataStore.KEY_GRADE_SH, 0),
            gradeS = prefs.getInt(WidgetDataStore.KEY_GRADE_S_RAW, 0),
            gradeA = prefs.getInt(WidgetDataStore.KEY_GRADE_A_RAW, 0),
            profileColour = prefs.getString(WidgetDataStore.KEY_PROFILE_COLOUR, null),
            layout = layout ?: storedLayout(prefs),
            skills = WidgetDataStore.getSkillsData(context),
        )
    }

    private fun storedMode(prefs: SharedPreferences): String =
        prefs.getString(WidgetDataStore.KEY_WIDGET_MODE, null)
            ?.takeIf { it in WidgetMode.ALL }
            ?: "std"

    private fun storedLayout(prefs: SharedPreferences): String =
        prefs.getString(WidgetDataStore.KEY_WIDGET_LAYOUT, null)
            ?.takeIf { it == "stats" || it == "skills" }
            ?: "stats"

    fun buildData(
        user: UserDto,
        mode: String = "std",
        layout: String = "stats",
        skills: SignatureRenderer.SkillsData? = null,
    ): SignatureRenderer.Data {
        val stats = user.statistics
        val grades = stats?.gradeCounts
        return SignatureRenderer.Data(
            username = user.username.orEmpty(),
            playmode = mode,
            countryCode = (user.country?.code ?: user.countryCode).orEmpty(),
            countryName = user.country?.name.orEmpty(),
            level = stats?.levelCurrent ?: 0,
            levelProgressPercent = ((stats?.levelProgress ?: 0.0) * 100).toInt().coerceIn(0, 100),
            pp = formatNumberGrouped((stats?.pp ?: 0.0).toLong()),
            medals = formatNumberGrouped(user.achievements.size.toLong()),
            playtime = formatPlaytimeSig(stats?.playTime ?: 0),
            globalRank = stats?.globalRank?.let { "#${formatNumberGrouped(it.toLong())}" }.orEmpty(),
            countryRank = stats?.countryRank?.let { "#${formatNumberGrouped(it.toLong())}" }.orEmpty(),
            rankedScore = formatNumberGrouped(stats?.rankedScore ?: 0L),
            playCount = formatNumberGrouped((stats?.playCount ?: 0).toLong()),
            totalScore = formatNumberGrouped(stats?.totalScore ?: 0L),
            totalHits = formatNumberGrouped(stats?.totalHits ?: 0L),
            replays = formatNumberGrouped((stats?.replaysWatchedByOthers ?: 0).toLong()),
            acc = String.format(Locale.US, "%.2f%%", accuracyPercent(stats?.accuracy ?: 0.0)),
            maxCombo = "${formatNumberGrouped(stats?.maximumCombo ?: 0L)}x",
            bp = "-",
            firstPlace = "-",
            gradeSsh = grades?.ssh ?: 0,
            gradeSs = grades?.ss ?: 0,
            gradeSh = grades?.sh ?: 0,
            gradeS = grades?.s ?: 0,
            gradeA = grades?.a ?: 0,
            profileColour = user.profileColour,
            layout = layout,
            skills = skills,
        )
    }
}
