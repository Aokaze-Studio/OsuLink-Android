/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.local

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import java.util.Locale
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import net.aokaze.osulink.core.util.accuracyPercent
import net.aokaze.osulink.core.util.formatDuration
import net.aokaze.osulink.core.util.formatNumber
import net.aokaze.osulink.core.util.formatNumberGrouped
import net.aokaze.osulink.core.util.formatPlaytimeSig
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.widget.PpWidgetProvider
import net.aokaze.osulink.widget.ProfileLargeWidgetProvider
import net.aokaze.osulink.widget.SignatureRenderer
import net.aokaze.osulink.widget.StatsWidgetProvider
import net.aokaze.osulink.widget.WidgetBitmapCache

private val lenientJson = Json { ignoreUnknownKeys = true }

object WidgetDataStore {
    const val PREFS_NAME = "osu_panel_widgets"
    const val KEY_USERNAME = "widget_username"
    const val KEY_USER_ID = "widget_user_id"
    const val KEY_WIDGET_MODE = "widget_mode"
    const val KEY_WIDGET_LAYOUT = "widget_layout"
    const val KEY_SKILLS_JSON = "widget_skills_json"
    const val KEY_PP = "widget_pp"
    const val KEY_GLOBAL_RANK = "widget_global_rank"
    const val KEY_COUNTRY_RANK = "widget_country_rank"
    const val KEY_LEVEL = "widget_level"
    const val KEY_LEVEL_PROGRESS = "widget_level_progress"
    const val KEY_COVER_URL = "widget_cover_url"
    const val KEY_AVATAR_URL = "widget_avatar_url"
    const val KEY_ACCURACY = "widget_accuracy"
    const val KEY_PLAY_COUNT = "widget_play_count"
    const val KEY_PLAY_TIME = "widget_play_time"
    const val KEY_TOTAL_HITS = "widget_total_hits"
    const val KEY_MAX_COMBO = "widget_max_combo"
    const val KEY_RANKED_SCORE = "widget_ranked_score"
    const val KEY_TOTAL_SCORE = "widget_total_score"
    const val KEY_GRADE_SS = "widget_grade_ss"
    const val KEY_GRADE_S = "widget_grade_s"
    const val KEY_GRADE_A = "widget_grade_a"
    const val KEY_COUNTRY_CODE = "widget_country_code"
    const val KEY_COUNTRY_NAME = "widget_country_name"
    const val KEY_MEDALS_COUNT = "widget_medals_count"
    const val KEY_PLAYTIME_SIG = "widget_playtime_sig"
    const val KEY_REPLAYS = "widget_replays"
    const val KEY_BP = "widget_bp"
    const val KEY_FIRST_PLACE = "widget_first_place"
    const val KEY_PROFILE_COLOUR = "widget_profile_colour"
    const val KEY_GRADE_SSH = "widget_grade_ssh"
    const val KEY_GRADE_SS_RAW = "widget_grade_ss_raw"
    const val KEY_GRADE_SH = "widget_grade_sh"
    const val KEY_GRADE_S_RAW = "widget_grade_s_raw"
    const val KEY_GRADE_A_RAW = "widget_grade_a_raw"
    const val KEY_RECENT_TITLE = "widget_recent_title"
    const val KEY_RECENT_ARTIST = "widget_recent_artist"
    const val KEY_RECENT_VERSION = "widget_recent_version"
    const val KEY_RECENT_STAR = "widget_recent_star"
    const val KEY_RECENT_COVER_URL = "widget_recent_cover_url"
    const val KEY_RECENT_BEATMAPSET_ID = "widget_recent_beatmapset_id"
    const val KEY_RECENT_PP = "widget_recent_pp"
    const val KEY_RECENT_SCORE = "widget_recent_score"
    const val KEY_RECENT_ACC = "widget_recent_acc"
    const val KEY_RECENT_GRADE = "widget_recent_grade"
    const val KEY_RECENT_DATE = "widget_recent_date"
    const val KEY_RECENT_MODE = "widget_recent_mode"
    const val KEY_RECENT_HAS_DATA = "widget_recent_has_data"

    fun isLoggedIn(prefs: SharedPreferences): Boolean =
        prefs.getString(KEY_USER_ID, null)?.isNotBlank() == true

    fun getWidgetMode(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WIDGET_MODE, null)?.takeIf { it in net.aokaze.osulink.widget.WidgetMode.ALL }
            ?: "std"
    }

    fun getWidgetLayout(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WIDGET_LAYOUT, null)?.takeIf { it == "stats" || it == "skills" }
            ?: "stats"
    }

    fun setWidgetLayout(context: Context, layout: String) {
        if (layout != "stats" && layout != "skills") return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WIDGET_LAYOUT, layout)
            .apply()
        updateAllWidgets(context)
    }

    fun getSkillsData(context: Context): SignatureRenderer.SkillsData? {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SKILLS_JSON, null) ?: return null
        val data = runCatching { lenientJson.decodeFromString<SignatureRenderer.SkillsData>(json) }.getOrNull()
            ?: return null
        if (data.radarSkills.all { it.percent == 0f }) return null
        return data
    }

    fun setSkillsData(context: Context, data: SignatureRenderer.SkillsData) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SKILLS_JSON, Json.encodeToString(data))
            .apply()
        updateAllWidgets(context)
    }

    fun setWidgetMode(context: Context, mode: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WIDGET_MODE, mode)
            .apply()
        updateAllWidgets(context)
    }

    private val widgetProviders: List<(Context) -> Unit> = listOf(
        { ProfileLargeWidgetProvider().refreshNow(it) },
        { StatsWidgetProvider().refreshNow(it) },
        { PpWidgetProvider().refreshNow(it) },
        { net.aokaze.osulink.widget.RecentPlayWidgetProvider().refreshNow(it) },
    )

    fun updateWithUser(context: Context, user: UserDto) {
        val stats = user.statistics
        val grades = stats?.gradeCounts
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USERNAME, user.username.orEmpty())
            .putString(KEY_USER_ID, "#${user.id}")
            .putString(KEY_PP, formatNumberGrouped((stats?.pp ?: 0.0).toLong()))
            .putString(
                KEY_GLOBAL_RANK,
                stats?.globalRank?.let { "#${formatNumberGrouped(it.toLong())}" }.orEmpty(),
            )
            .putString(
                KEY_COUNTRY_RANK,
                stats?.countryRank?.let { "#${formatNumberGrouped(it.toLong())}" }.orEmpty(),
            )
            .putInt(KEY_LEVEL, stats?.levelCurrent ?: 0)
            .putFloat(KEY_LEVEL_PROGRESS, (stats?.levelProgress ?: 0.0).toFloat().coerceIn(0f, 1f))
            .putString(KEY_COVER_URL, user.coverUrl.orEmpty())
            .putString(KEY_AVATAR_URL, user.avatarUrl.orEmpty())
            .putString(KEY_ACCURACY, String.format(Locale.US, "%.2f%%", accuracyPercent(stats?.accuracy ?: 0.0)))
            .putString(KEY_PLAY_COUNT, formatNumberGrouped((stats?.playCount ?: 0).toLong()))
            .putString(KEY_PLAY_TIME, formatDuration(stats?.playTime ?: 0))
            .putString(KEY_TOTAL_HITS, formatNumberGrouped(stats?.totalHits ?: 0L))
            .putString(KEY_MAX_COMBO, "${formatNumberGrouped(stats?.maximumCombo ?: 0L)}x")
            .putString(KEY_RANKED_SCORE, formatNumber(stats?.rankedScore ?: 0L))
            .putString(KEY_TOTAL_SCORE, formatNumber(stats?.totalScore ?: 0L))
            .putInt(KEY_GRADE_SS, (grades?.ss ?: 0) + (grades?.ssh ?: 0))
            .putInt(KEY_GRADE_S, (grades?.s ?: 0) + (grades?.sh ?: 0))
            .putInt(KEY_GRADE_A, grades?.a ?: 0)
            .putString(KEY_COUNTRY_CODE, (user.country?.code ?: user.countryCode).orEmpty())
            .putString(KEY_COUNTRY_NAME, user.country?.name.orEmpty())
            .putString(KEY_MEDALS_COUNT, formatNumberGrouped(user.achievements.size.toLong()))
            .putString(KEY_PLAYTIME_SIG, formatPlaytimeSig(stats?.playTime ?: 0))
            .putString(KEY_REPLAYS, formatNumberGrouped((stats?.replaysWatchedByOthers ?: 0).toLong()))
            .putString(KEY_BP, "-")
            .putString(KEY_FIRST_PLACE, "-")
            .putString(KEY_PROFILE_COLOUR, user.profileColour.orEmpty())
            .putInt(KEY_GRADE_SSH, grades?.ssh ?: 0)
            .putInt(KEY_GRADE_SS_RAW, grades?.ss ?: 0)
            .putInt(KEY_GRADE_SH, grades?.sh ?: 0)
            .putInt(KEY_GRADE_S_RAW, grades?.s ?: 0)
            .putInt(KEY_GRADE_A_RAW, grades?.a ?: 0)
            .apply()
        updateAllWidgets(context)
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        WidgetBitmapCache.clearAll(context)
        updateAllWidgets(context)
    }

    fun updateWithRecentPlay(context: Context, score: net.aokaze.osulink.data.model.ScoreDto) {
        val beatmap = score.beatmap ?: return
        val set = score.beatmapset ?: score.beatmap?.beatmapset ?: return
        val title = set.titleUnicode?.takeIf { it.isNotBlank() } ?: set.title
        val artist = set.artistUnicode?.takeIf { it.isNotBlank() } ?: set.artist
        val cover = set.covers?.card2x ?: set.covers?.card ?: set.covers?.cover2x ?: set.covers?.cover
        val star = "%.2f".format(Locale.US, beatmap.difficultyRating)
        val accuracy = "%.2f%%".format(Locale.US, accuracyPercent(score.accuracy))
        val ppText = score.pp?.let { formatNumberGrouped(it.toLong()) }.orEmpty()
        val scoreText = formatNumber(score.score)
        val mode = score.mode ?: beatmap.mode ?: "osu"
        val date = score.createdAt?.take(10).orEmpty()

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT_TITLE, title)
            .putString(KEY_RECENT_ARTIST, artist)
            .putString(KEY_RECENT_VERSION, beatmap.version)
            .putString(KEY_RECENT_STAR, star)
            .putString(KEY_RECENT_COVER_URL, cover.orEmpty())
            .putInt(KEY_RECENT_BEATMAPSET_ID, set.id)
            .putString(KEY_RECENT_PP, ppText)
            .putString(KEY_RECENT_SCORE, scoreText)
            .putString(KEY_RECENT_ACC, accuracy)
            .putString(KEY_RECENT_GRADE, (score.rank ?: "").uppercase())
            .putString(KEY_RECENT_DATE, date)
            .putString(KEY_RECENT_MODE, mode)
            .putBoolean(KEY_RECENT_HAS_DATA, true)
            .apply()

        updateAllWidgets(context)
    }

    fun clearRecentPlay(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_RECENT_TITLE)
            .remove(KEY_RECENT_ARTIST)
            .remove(KEY_RECENT_VERSION)
            .remove(KEY_RECENT_STAR)
            .remove(KEY_RECENT_COVER_URL)
            .remove(KEY_RECENT_BEATMAPSET_ID)
            .remove(KEY_RECENT_PP)
            .remove(KEY_RECENT_SCORE)
            .remove(KEY_RECENT_ACC)
            .remove(KEY_RECENT_GRADE)
            .remove(KEY_RECENT_DATE)
            .remove(KEY_RECENT_MODE)
            .putBoolean(KEY_RECENT_HAS_DATA, false)
            .apply()
        WidgetBitmapCache.prune(context, "recent_cover_")
        net.aokaze.osulink.widget.RecentPlayStateStore.set(
            context,
            net.aokaze.osulink.widget.RecentPlayStateStore.LOADING,
        )
        updateAllWidgets(context)
    }

    fun updateAllWidgets(context: Context) {
        Handler(Looper.getMainLooper()).postDelayed({
            for (repaint in widgetProviders) {
                runCatching { repaint(context) }
            }
        }, 150L)
    }
}
