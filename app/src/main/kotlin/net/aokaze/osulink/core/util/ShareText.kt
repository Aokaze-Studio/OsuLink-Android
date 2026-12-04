/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

fun buildShareText(
    name: String,
    url: String,
    owner: String? = null,
    ownerUrl: String? = null,
): String = buildString {
    append(name.trim())
    append('\n')
    append(url.trim())
    val cleanOwner = owner?.trim().orEmpty()
    val cleanOwnerUrl = ownerUrl?.trim().orEmpty()
    if (cleanOwner.isNotEmpty() && cleanOwnerUrl.isNotEmpty()) {
        append("\n\n")
        append(cleanOwner)
        append('\n')
        append(cleanOwnerUrl)
    }
}
