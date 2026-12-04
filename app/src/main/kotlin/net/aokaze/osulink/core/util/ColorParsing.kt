/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.util

import androidx.compose.ui.graphics.Color

internal fun parseHexColor(hex: String?): Color? {
    if (hex == null || !hex.matches(Regex("^#[0-9a-fA-F]{6}$"))) return null
    return Color(("FF" + hex.substring(1)).toLong(16))
}
