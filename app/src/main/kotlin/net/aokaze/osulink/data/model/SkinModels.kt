/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SkinDto(
    @SerialName("s") val slug: String = "",
    @SerialName("n") val name: String = "",
    @SerialName("a") val author: String? = null,
    @SerialName("as") val authorSlug: String? = null,
    @SerialName("i") val image: String? = null,
    @SerialName("u") val uses: Long? = null,
    @SerialName("m") val modes: List<String> = emptyList(),
) {
    val previewUrl: String?
        get() = image?.trim()?.takeIf { it.isNotEmpty() }

    val detailUrl: String
        get() = "https://osuskins.org/skin/$slug/"

    val matches: String
        get() = "$name ${author.orEmpty()}".lowercase()
}

data class SkinDetail(
    val summary: SkinDto,
    val creator: String?,
    val modes: List<String>,
    val uses: Long?,
    val downloadSize: String?,
    val iniVersion: String?,
    val fileCount: String?,
    val hasHdAssets: Boolean,
    val hasHitsounds: Boolean,
    val hasCustomCursor: Boolean,
    val hasCursorTrail: Boolean,
    val previewUrl: String?,
    val downloadUrl: String?,
    val creatorUrl: String?,
    val forumTitle: String?,
    val description: String?,
    val downloadHost: String?,
    val linkChecked: String?,
    val comboColors: List<String>,
)
