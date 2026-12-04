/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.bridge

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BridgePingDto(
    val ok: Boolean = false,
    val name: String = "",
    val version: String = "",
    val os: String = "",
)

@Serializable
data class BridgeDownloadRequest(
    @SerialName("beatmapset_id") val beatmapsetId: Int,
    @SerialName("beatmap_id") val beatmapId: Int? = null,
    val mode: String? = null,
    val title: String? = null,
    val artist: String? = null,
    @SerialName("download_url") val downloadUrl: String,
    @SerialName("fallback_urls") val fallbackUrls: List<String> = emptyList(),
    val kind: String = "beatmap",
)

@Serializable
data class BridgeJobDto(
    val id: String = "",
    @SerialName("beatmapset_id") val beatmapsetId: Int = 0,
    @SerialName("beatmap_id") val beatmapId: Int? = null,
    val mode: String? = null,
    val title: String = "",
    val artist: String = "",
    val status: String = "",
    val progress: Double = 0.0,
    @SerialName("downloaded_bytes") val downloadedBytes: Long = 0,
    @SerialName("total_bytes") val totalBytes: Long = 0,
    val error: String? = null,
    @SerialName("file_name") val fileName: String? = null,
    @SerialName("import_status") val importStatus: String = "none",
)

@Serializable
data class BridgeImportResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)
