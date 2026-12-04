/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R

@Composable
fun GradeBadge(
    rank: String,
    modifier: Modifier = Modifier,
    height: Dp = 22.dp,
) {
    val res = when (rank.uppercase()) {
        "SSH", "XH" -> R.drawable.grade_ssh
        "SS", "X" -> R.drawable.grade_ss
        "SH" -> R.drawable.grade_sh
        "S" -> R.drawable.grade_s
        "A" -> R.drawable.grade_a
        "B" -> R.drawable.grade_b
        "C" -> R.drawable.grade_c
        "D" -> R.drawable.grade_d
        "F" -> R.drawable.grade_f
        else -> return
    }
    Image(
        painter = painterResource(res),
        contentDescription = rank,
        contentScale = ContentScale.Fit,
        modifier = modifier.height(height),
    )
}

@Composable
fun GradeChipIcon(
    rank: String,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
) {
    val res = when (rank.uppercase()) {
        "SSH", "XH" -> R.drawable.grade_ssh
        "SS", "X" -> R.drawable.grade_ss
        "SH" -> R.drawable.grade_sh
        "S" -> R.drawable.grade_s
        "A" -> R.drawable.grade_a
        else -> return
    }
    Image(
        painter = painterResource(res),
        contentDescription = rank,
        contentScale = ContentScale.FillHeight,
        modifier = modifier.height(height),
    )
}
