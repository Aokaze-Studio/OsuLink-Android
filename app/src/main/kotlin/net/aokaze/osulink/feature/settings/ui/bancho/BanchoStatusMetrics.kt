/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui.bancho

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.data.repository.BanchoService
import net.aokaze.osulink.data.repository.BanchoStatus

internal data class BanchoMetrics(
    val totalServices: Int,
    val knownServices: Int,
    val operational: Int,
    val degraded: Int,
    val outage: Int,
    val unknown: Int,
    val average: Double?,
    val minimum: Double?,
    val maximum: Double?,
    val stableOnline: Int?,
    val lazerOnline: Int?,
    val stableRooms: Int?,
    val lazerRooms: Int?,
    val totalOnline: Int?,
    val totalRooms: Int?,
    val stableShare: Float?,
    val stableRoomShare: Float?,
    val lazerRoomShare: Float?,
    val perRoom: Float?,
    val coverage: Float,
)

internal fun metricsOf(status: BanchoStatus): BanchoMetrics {
    val values = status.services.mapNotNull { it.availability }
    val totalOnline = listOfNotNull(status.stableOnline, status.lazerOnline)
        .takeIf { it.isNotEmpty() }
        ?.sum()
    val totalRooms = listOfNotNull(status.stableRooms, status.lazerRooms)
        .takeIf { it.isNotEmpty() }
        ?.sum()
    val stableShare = if (status.stableOnline != null && totalOnline != null && totalOnline > 0) {
        status.stableOnline.toFloat() / totalOnline
    } else {
        null
    }
    val stableRoomShare = if (status.stableRooms != null && totalRooms != null && totalRooms > 0) {
        status.stableRooms.toFloat() / totalRooms
    } else {
        null
    }
    val perRoom = if (totalOnline != null && totalRooms != null && totalRooms > 0) {
        totalOnline.toFloat() / totalRooms
    } else {
        null
    }
    val lazerRoomShare = if (status.lazerRooms != null && totalRooms != null && totalRooms > 0) {
        status.lazerRooms.toFloat() / totalRooms
    } else {
        null
    }
    val totalServices = status.services.size
    val knownServices = values.size

    return BanchoMetrics(
        totalServices = totalServices,
        knownServices = knownServices,
        operational = values.count { severityOf(it) == Severity.NORMAL },
        degraded = values.count { severityOf(it) == Severity.DEGRADED },
        outage = values.count { severityOf(it) == Severity.OUTAGE },
        unknown = totalServices - knownServices,
        average = values.takeIf { it.isNotEmpty() }?.average(),
        minimum = values.minOrNull(),
        maximum = values.maxOrNull(),
        stableOnline = status.stableOnline,
        lazerOnline = status.lazerOnline,
        stableRooms = status.stableRooms,
        lazerRooms = status.lazerRooms,
        totalOnline = totalOnline,
        totalRooms = totalRooms,
        stableShare = stableShare,
        stableRoomShare = stableRoomShare,
        lazerRoomShare = lazerRoomShare,
        perRoom = perRoom,
        coverage = if (totalServices > 0) knownServices.toFloat() / totalServices else 0f,
    )
}

internal fun formatCount(value: Int?): String = value?.let(::formatNumber) ?: "—"

internal enum class Severity {
    NORMAL,
    DEGRADED,
    OUTAGE,
    UNKNOWN,
}

internal fun severityOf(value: Double?): Severity = when {
    value == null -> Severity.UNKNOWN
    value < 95 -> Severity.OUTAGE
    value < 99 -> Severity.DEGRADED
    else -> Severity.NORMAL
}

internal fun overallSeverity(status: BanchoStatus): Severity {
    val values = status.services.map { it.availability }
    val known = values.filterNotNull()
    return when {
        known.isEmpty() -> Severity.UNKNOWN
        known.any { it < 95 } -> Severity.OUTAGE
        known.any { it < 99 } -> Severity.DEGRADED
        values.any { it == null } -> Severity.UNKNOWN
        else -> Severity.NORMAL
    }
}

@Composable
internal fun Severity.color(scheme: androidx.compose.material3.ColorScheme): Color = when (this) {
    Severity.NORMAL -> scheme.primary
    Severity.DEGRADED -> OsuColors.amber
    Severity.OUTAGE -> scheme.error
    Severity.UNKNOWN -> scheme.onSurfaceVariant
}

internal fun Severity.labelRes(): Int = when (this) {
    Severity.NORMAL -> R.string.bancho_status_operational
    Severity.DEGRADED -> R.string.bancho_status_degraded_short
    Severity.OUTAGE -> R.string.bancho_status_outage_short
    Severity.UNKNOWN -> R.string.bancho_status_unknown_short
}

internal fun BanchoService.labelRes(): Int = when (this) {
    BanchoService.PUBLIC_API -> R.string.bancho_status_service_public_api
    BanchoService.PRIVATE_API -> R.string.bancho_status_service_private_api
    BanchoService.BANCHO -> R.string.bancho_status_service_bancho
    BanchoService.OSU_WEB -> R.string.bancho_status_service_web
    BanchoService.SPECTATOR -> R.string.bancho_status_service_spectator
    BanchoService.BEATMAP_MIRRORS -> R.string.bancho_status_service_mirrors
}

internal fun formatAvailability(value: Double?): String {
    if (value == null) return "—"
    return if (abs(value - value.roundToInt()) < 0.05) {
        "${value.roundToInt()}%"
    } else {
        String.format(Locale.getDefault(), "%.1f%%", value)
    }
}

internal fun formatNumber(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)
