/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun AutoFitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = 1,
    minFontSize: TextUnit = 8.sp,
    textAlign: TextAlign? = null,
) {
    if (text.isEmpty()) return
    val textMeasurer = rememberTextMeasurer()

    val resolvedStyle = style.merge(LocalTextStyle.current)
    val startSize = if (resolvedStyle.fontSize != TextUnit.Unspecified && resolvedStyle.fontSize.value > 0f) {
        resolvedStyle.fontSize.value
    } else {
        14f
    }

    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth
        val fittedSize = if (widthPx == Constraints.Infinity) {
            startSize.sp
        } else {
            remember(text, resolvedStyle, widthPx, maxLines) {
                val requestedFloor =
                    if (minFontSize != TextUnit.Unspecified && minFontSize.value > 0f) minFontSize.value else 8f

                val floor = minOf(requestedFloor, startSize)
                var size = startSize
                var best = floor
                while (size >= floor) {
                    val measured = textMeasurer.measure(
                        text = text,
                        style = resolvedStyle.copy(fontSize = size.sp),
                        overflow = TextOverflow.Ellipsis,
                        softWrap = true,
                        maxLines = maxLines,
                        constraints = Constraints(maxWidth = widthPx),
                    )
                    val fits = measured.lineCount <= maxLines &&
                        !measured.hasVisualOverflow &&
                        measured.size.width <= widthPx
                    if (fits) {
                        best = size
                        break
                    }
                    size -= 0.5f
                }
                best.sp
            }
        }
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = resolvedStyle.copy(fontSize = fittedSize),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
        )
    }
}
