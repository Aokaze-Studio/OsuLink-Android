/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

import android.content.res.Resources
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.util.Locale
import net.aokaze.osulink.R

fun formatDuration(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return "${hours}h ${minutes}m"
}

fun accuracyPercent(accuracy: Double): Double =
    if (accuracy <= 1.0) accuracy * 100 else accuracy

fun formatStat(value: Double): String = value.format1()

fun formatNumber(number: Long): String = when {
    number >= 1_000_000 -> "${(number / 1_000_000.0).format1() }M"
    number >= 1_000 -> "${(number / 1_000.0).format1()}K"
    else -> number.toString()
}

fun formatScore(score: Long): String = when {
    score >= 1_000_000 -> "${(score / 1_000_000.0).format2()}M"
    score >= 1_000 -> "${(score / 1_000.0).format1()}K"
    else -> score.toString()
}

fun formatAudioDuration(positionSeconds: Int, totalSeconds: Int?): String {
    val pos = formatMSS(positionSeconds)
    val total = totalSeconds?.let { formatMSS(it) }
    return if (total != null) "$pos / $total" else pos
}

private fun formatMSS(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

private fun Double.format1(): String =
    if (this == toLong().toDouble()) toLong().toString() else String.format("%.1f", this)

private fun Double.format2(): String = String.format("%.2f", this)

private fun monthName(resources: Resources, month: Int): String = when (month) {
    1 -> resources.getString(R.string.month_january)
    2 -> resources.getString(R.string.month_february)
    3 -> resources.getString(R.string.month_march)
    4 -> resources.getString(R.string.month_april)
    5 -> resources.getString(R.string.month_may)
    6 -> resources.getString(R.string.month_june)
    7 -> resources.getString(R.string.month_july)
    8 -> resources.getString(R.string.month_august)
    9 -> resources.getString(R.string.month_september)
    10 -> resources.getString(R.string.month_october)
    11 -> resources.getString(R.string.month_november)
    else -> resources.getString(R.string.month_december)
}

fun formatLongDate(iso: String, resources: Resources): String = runCatching {
    val d = OffsetDateTime.parse(iso)
    "${d.dayOfMonth} ${monthName(resources, d.monthValue)} ${d.year}"
}.getOrElse { iso.take(10) }

fun formatAchievedDate(iso: String, resources: Resources): String = runCatching {
    val d = OffsetDateTime.parse(iso)
    "${d.year}, ${monthName(resources, d.monthValue)}, ${d.dayOfMonth}"
}.getOrElse { iso.take(10) }

fun formatNumberGrouped(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

fun formatPlaytimeSig(seconds: Int): String {
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    return if (days > 0) "${days}d ${hours}h ${minutes}m" else "${hours}h ${minutes}m"
}
