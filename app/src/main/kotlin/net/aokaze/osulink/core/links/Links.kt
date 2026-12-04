/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.links

import net.aokaze.osulink.core.config.Env

object Links {
    fun userPage(userId: Int): String = "${Env.OSU_WEB_BASE_URL}/users/$userId"

    fun beatmapsetPage(beatmapsetId: Int): String =
        "${Env.OSU_WEB_BASE_URL}/beatmapsets/$beatmapsetId"

    fun newsPost(slug: String): String = "${Env.OSU_WEB_BASE_URL}/home/news/$slug"

    val newsPage: String = "${Env.OSU_WEB_BASE_URL}/home/news"

    val osuEventsPage: String = "${Env.OSU_WEB_BASE_URL}/community/events"

    fun beatmapCover(beatmapsetId: Int): String =
        "${Env.OSU_ASSETS_BASE_URL}/beatmaps/$beatmapsetId/covers/cover@2x.jpg"

    fun accountEditPage(): String = "${Env.OSU_WEB_BASE_URL}/home/account/edit"

    fun skillsUser(userName: String): String = "${Env.SKILLS_BASE_URL}/user/$userName"

    val privacyPolicy: String = "${Env.AOKAZE_WEB_BASE_URL}/secure/privacy_policy/"
    val termsOfService: String = "${Env.AOKAZE_WEB_BASE_URL}/secure/terms_%20service/"
    val storePage: String = "${Env.AOKAZE_WEB_BASE_URL}/pages/app-detail?pckg=net.aokaze.osulink"
    val githubRepository: String = Env.GITHUB_REPOSITORY_URL
    val discordInvite: String = Env.DISCORD_INVITE_URL
    val telegramGroup: String = Env.TELEGRAM_GROUP_URL

    val beatmapDownloadMirrors: List<(Int) -> String> = listOf(
        { id -> "https://osu.direct/api/d/$id" },
        { id -> "https://catboy.best/d/$id" },
        { id -> "https://api.nerinyan.moe/d/$id?nv=1" },
    )
}
