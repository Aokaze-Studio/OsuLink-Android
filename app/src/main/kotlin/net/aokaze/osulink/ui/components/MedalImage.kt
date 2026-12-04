/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.core.util.formatAchievedDate
import net.aokaze.osulink.data.medal.MedalAssets
import net.aokaze.osulink.data.medal.MedalService

@Composable
fun MedalImage(
    name: String,
    grouping: String,
    slug: String?,
    description: String,
    achievementId: Int?,
    achieved: Boolean,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {

    val local = remember(slug, achievementId) {
        medalLocalInfo(slug, achievementId, name, grouping, description)
    }
    val assetPath = local.assetPath
    val displayName = local.displayName

    val context = LocalContext.current

    val bitmap by produceState<ImageBitmap?>(
        initialValue = assetPath?.let { MedalAssets.peek(it) },
        context,
        assetPath,
    ) {
        if (assetPath == null || value != null) return@produceState
        value = withContext(Dispatchers.IO) { MedalAssets.get(context, assetPath) }
    }

    val bmp = bitmap

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {

        Crossfade(targetState = bmp, label = "medalImageFade") { ready ->
            if (ready != null) {
                MedalArtwork(
                    bitmap = ready,
                    contentDescription = displayName,
                    achieved = achieved,
                    size = size,
                )
            }
        }

    }
}

@Composable
fun MedalDetailDialog(
    name: String,
    grouping: String,
    slug: String?,
    description: String,
    achievementId: Int?,
    achievedAt: String?,
    achieved: Boolean,
    onDismiss: () -> Unit,
) {
    val local = remember(slug, achievementId) {
        medalLocalInfo(slug, achievementId, name, grouping, description)
    }
    val context = LocalContext.current

    val bitmap by produceState<ImageBitmap?>(
        initialValue = local.assetPath?.let { MedalAssets.peek(it) },
        context,
        local.assetPath,
    ) {
        if (local.assetPath == null || value != null) return@produceState
        value = withContext(Dispatchers.IO) { MedalAssets.get(context, local.assetPath) }
    }

    val bmp = bitmap

    ItemDetailDialog(
        title = local.displayName,
        description = local.displayDesc,
        dateText = achievedAt?.let { formatAchievedDate(it, context.resources) },
        achieved = achieved,
        onDismiss = onDismiss,
        imageContent = {

            Crossfade(targetState = bmp, label = "medalDialogFade") { ready ->
                if (ready != null) {
                    MedalArtwork(
                        bitmap = ready,
                        contentDescription = local.displayName,
                        achieved = achieved,
                        size = 100.dp,
                    )
                }
            }
        },
    )
}

private const val LOCKED_MEDAL_BRIGHTNESS = 0.50f
private const val LOCKED_MEDAL_SATURATION = 0.15f

@Composable
private fun MedalArtwork(
    bitmap: ImageBitmap,
    contentDescription: String,
    achieved: Boolean,
    size: Dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            colorFilter = if (!achieved) lockedMedalColorFilter() else null,
        )
    }
}

private fun lockedMedalColorFilter(): ColorFilter {
    val grayscale = ColorMatrix().apply { setToSaturation(LOCKED_MEDAL_SATURATION) }
    val values = grayscale.values.copyOf()
    for (index in 0 until 15) {
        values[index] *= LOCKED_MEDAL_BRIGHTNESS
    }
    return ColorFilter.colorMatrix(ColorMatrix(values))
}

private data class MedalLocalInfo(
    val assetPath: String?,
    val displayName: String,
    val displayDesc: String,
)

private fun medalLocalInfo(
    slug: String?,
    achievementId: Int?,
    name: String,
    grouping: String,
    description: String,
): MedalLocalInfo {
    val local = run {
        val service = MedalService
        if (!service.isReady) return@run null
        if (!slug.isNullOrEmpty()) {
            service.bySlug(slug) ?: service.byAchievementId(achievementId ?: -1)
        } else {
            service.byAchievementId(achievementId ?: -1)
        }
    }
    return MedalLocalInfo(
        assetPath = local?.localAssetPath
            ?: if (!slug.isNullOrEmpty()) "medals/$grouping/$slug.png" else null,
        displayName = local?.displayName?.takeIf { it.isNotEmpty() } ?: name,
        displayDesc = local?.description?.takeIf { it.isNotEmpty() } ?: description,
    )
}
