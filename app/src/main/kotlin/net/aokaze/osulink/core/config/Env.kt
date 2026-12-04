/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.config

object Env {

    const val WORKER_API_BASE_URL = "https://api-osulink.zhyllanfyllah.my.id"
    const val API_BASE_URL = "https://osu.ppy.sh/api/v2"
    const val AUTHORIZE_ENDPOINT = "https://osu.ppy.sh/oauth/authorize"
    const val TOKEN_ENDPOINT = "https://osu.ppy.sh/oauth/token"
    const val REDIRECT_URI = "osulink://callback"

    const val OSU_WEB_BASE_URL = "https://osu.ppy.sh"
    const val OSU_ASSETS_BASE_URL = "https://assets.ppy.sh"
    const val AOKAZE_WEB_BASE_URL = "https://aokazestudio.zhyllanfyllah.my.id"
    const val GITHUB_REPOSITORY_URL = "https://github.com/Aokaze-Studio/OsuLink-Android"
    const val SKILLS_BASE_URL = "https://osuskills.com"
    const val DISCORD_INVITE_URL = "https://discord.gg/sRjmAexq4k"
    const val TELEGRAM_GROUP_URL = "https://t.me/osulink"

    const val CONNECT_TIMEOUT_SECONDS = 20L
    const val READ_TIMEOUT_SECONDS = 20L
    const val WORKER_TIMEOUT_SECONDS = 30L

    val SCOPES: List<String> = listOf("identify", "public", "friends.read")
}
