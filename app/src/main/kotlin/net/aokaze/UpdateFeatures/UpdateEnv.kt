/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.UpdateFeatures

object UpdateEnv {

    const val PACKAGE_NAME = "net.aokaze.osulink"
    const val GITHUB_OWNER = "Aokaze-Studio"
    const val GITHUB_REPO = "OsuLink-Android"

    val releasesApiUrl: String =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    val releasesPageUrl: String =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    val storePageUrl: String =
        "https://aokazestudio.zhyllanfyllah.my.id/pages/app-detail?pckg=$PACKAGE_NAME"

    val packageName: String? = null

    val checkIntervalMs: Long = 24L * 60 * 60 * 1000

    val prefsName: String = "aokaze_update_github"
}
