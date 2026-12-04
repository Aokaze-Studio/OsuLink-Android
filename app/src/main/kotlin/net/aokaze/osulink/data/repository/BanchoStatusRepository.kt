/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.data.repository

import java.io.IOException
import java.util.TimeZone
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import net.aokaze.osulink.data.remote.DatadogApi
import net.aokaze.osulink.data.remote.SharedWidgetDto

enum class BanchoService {
    PUBLIC_API,
    PRIVATE_API,
    BANCHO,
    OSU_WEB,
    SPECTATOR,
    BEATMAP_MIRRORS,
}

data class ServiceAvailability(
    val service: BanchoService,
    val availability: Double?,
)

data class BanchoStatus(
    val services: List<ServiceAvailability>,
    val stableOnline: Int?,
    val stableRooms: Int?,
    val lazerOnline: Int?,
    val lazerRooms: Int?,
    val updatedAt: Long,
)

class BanchoStatusRepository(
    private val api: DatadogApi,
) {

    suspend fun getStatus(): BanchoStatus = coroutineScope {
        val serviceJobs = SERVICE_WIDGETS.map { (service, widgetId) ->
            async { ServiceAvailability(service, query(widgetId)) }
        }
        val stableOnlineJob = async { query(STABLE_ONLINE_WIDGET) }
        val stableRoomsJob = async { query(STABLE_ROOMS_WIDGET) }
        val lazerOnlineJob = async { query(LAZER_ONLINE_WIDGET) }
        val lazerRoomsJob = async { query(LAZER_ROOMS_WIDGET) }

        val services = serviceJobs.awaitAll()
        val stableOnline = stableOnlineJob.await()
        val stableRooms = stableRoomsJob.await()
        val lazerOnline = lazerOnlineJob.await()
        val lazerRooms = lazerRoomsJob.await()

        if (services.all { it.availability == null } &&
            stableOnline == null &&
            stableRooms == null &&
            lazerOnline == null &&
            lazerRooms == null
        ) {
            throw IOException("Status server tidak tersedia")
        }

        BanchoStatus(
            services = services,
            stableOnline = stableOnline?.roundToInt(),
            stableRooms = stableRooms?.roundToInt(),
            lazerOnline = lazerOnline?.roundToInt(),
            lazerRooms = lazerRooms?.roundToInt(),
            updatedAt = System.currentTimeMillis(),
        )
    }

    private suspend fun query(widgetId: Long): Double? =
        runCatching {
            api.getSharedWidget(
                token = DASHBOARD_TOKEN,
                widgetId = widgetId,
                timezone = TimeZone.getDefault().id,
            ).scalarValue()
        }.getOrNull()

    private fun SharedWidgetDto.scalarValue(): Double? =
        responses.values
            .asSequence()
            .flatten()
            .flatMap { it.data.asSequence() }
            .mapNotNull { it.attributes?.value }
            .firstOrNull()

    private companion object {
        const val DASHBOARD_TOKEN = "irf3GA-d0487cdd379b9a8548c02e26a504dd29"

        val SERVICE_WIDGETS = linkedMapOf(
            BanchoService.PUBLIC_API to 1961846499648831L,
            BanchoService.PRIVATE_API to 1570976079021973L,
            BanchoService.BANCHO to 8602139842603546L,
            BanchoService.OSU_WEB to 8218534710482609L,
            BanchoService.SPECTATOR to 6967573161145458L,
            BanchoService.BEATMAP_MIRRORS to 663746165160541L,
        )

        const val STABLE_ONLINE_WIDGET = 2293111324350282L
        const val STABLE_ROOMS_WIDGET = 1376991842192949L
        const val LAZER_ONLINE_WIDGET = 1054148227343065L
        const val LAZER_ROOMS_WIDGET = 601079970133975L
    }
}
