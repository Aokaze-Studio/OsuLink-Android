/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import java.util.Locale
import net.aokaze.osulink.core.util.accuracyPercent
import net.aokaze.osulink.core.util.formatNumberGrouped
import net.aokaze.osulink.core.util.formatPlaytimeSig
import net.aokaze.osulink.data.model.UserDto

object SignatureDataMapper {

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
