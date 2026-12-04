/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

private val DiffStops = doubleArrayOf(0.1, 1.25, 2.0, 2.5, 3.3, 4.2, 4.9, 5.8, 6.7, 7.7, 9.0)

private val DiffColors = intArrayOf(
    0x4290FB,
    0x4FC0FF,
    0x4FFFD5,
    0x7CFF4F,
    0xF6F05C,
    0xFF8068,
    0xFF4E6F,
    0xC645B8,
    0x6563DE,
    0x18158E,
    0x000000,
)

fun difficultyColor(rating: Double): Color {
    if (rating < 0.1) return Color(0xFFAAAAAA)
    if (rating >= 9.0) return Color(0xFF000000)

    var index = 0
    while (index < DiffStops.lastIndex && rating > DiffStops[index + 1]) {
        index += 1
    }
    val start = DiffStops[index]
    val end = DiffStops[index + 1]
    val fraction = ((rating - start) / (end - start)).coerceIn(0.0, 1.0)

    val from = DiffColors[index]
    val to = DiffColors[index + 1]
    fun channel(shift: Int): Float {
        val a = ((from shr shift) and 0xFF) / 255.0
        val b = ((to shr shift) and 0xFF) / 255.0
        return (a.pow(2.2) + (b.pow(2.2) - a.pow(2.2)) * fraction).pow(1.0 / 2.2).toFloat()
    }

    return Color(channel(16), channel(8), channel(0))
}
