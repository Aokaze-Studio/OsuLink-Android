/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DatadogApi {

    @GET("dashboard/shared_widget_update/{token}/{widgetId}")
    suspend fun getSharedWidget(
        @Path("token") token: String,
        @Path("widgetId") widgetId: Long,
        @Query("timezone") timezone: String,
    ): SharedWidgetDto
}

@Serializable
data class SharedWidgetDto(
    val responses: Map<String, List<SharedWidgetResponseDto>> = emptyMap(),
)

@Serializable
data class SharedWidgetResponseDto(
    val type: String? = null,
    val data: List<SharedWidgetDataDto> = emptyList(),
)

@Serializable
data class SharedWidgetDataDto(
    val attributes: SharedWidgetAttributesDto? = null,
)

@Serializable
data class SharedWidgetAttributesDto(
    val value: Double? = null,
)
