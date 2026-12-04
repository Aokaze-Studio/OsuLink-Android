/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.core.image.PngBitmapLoader
import net.aokaze.osulink.core.image.PngSource

private val flagResCache = ConcurrentHashMap<String, Int>()

private val flagLoader = PngBitmapLoader(8 * 1024 * 1024)

private fun cacheKey(code: String, widthPx: Int, heightPx: Int) = "$code@${widthPx}x$heightPx"

private fun flagResId(context: Context, code: String): Int = flagResCache.getOrPut(code) {
    context.resources.getIdentifier(
        "flag_${code.lowercase()}", "drawable", context.packageName,
    )
}

fun preloadCountryFlags(
    context: Context,
    codes: Collection<String>,
    widthPx: Int,
    heightPx: Int,
) {
    for (code in codes) {
        val upper = code.uppercase()
        val key = cacheKey(upper, widthPx, heightPx)
        if (flagLoader.peek(key) != null) continue
        val resId = flagResId(context, upper)
        if (resId == 0) continue
        flagLoader.get(
            context = context,
            key = key,
            source = PngSource.Res(resId),
            exactWidth = widthPx,
            exactHeight = heightPx,
        )
    }
}

@Composable
fun CountryFlagImage(
    countryCode: String,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val code = countryCode.uppercase()
    val resId = remember(code) { flagResId(context, code) }

    val widthPx = with(density) { (size * 1.5f).roundToPx() }.coerceAtLeast(1)
    val heightPx = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val cacheKey = cacheKey(code, widthPx, heightPx)

    val bitmap by produceState<ImageBitmap?>(
        initialValue = flagLoader.peek(cacheKey),
        code, resId, widthPx, heightPx,
    ) {
        if (value == null && resId != 0) {
            value = withContext(Dispatchers.IO) {
                flagLoader.get(
                    context = context,
                    key = cacheKey,
                    source = PngSource.Res(resId),
                    exactWidth = widthPx,
                    exactHeight = heightPx,
                )
            }
        }
    }

    val flagModifier = modifier
        .size(width = size * 1.5f, height = size)
        .clip(RoundedCornerShape(2.dp))

    when {
        bitmap != null -> Image(
            bitmap = bitmap!!,
            contentDescription = code,
            contentScale = ContentScale.Crop,
            modifier = flagModifier,
        )

        resId != 0 -> Box(
            flagModifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        )

        else -> {

            Box(
                modifier = flagModifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = code,
                    fontSize = (size.value * 0.45f).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
