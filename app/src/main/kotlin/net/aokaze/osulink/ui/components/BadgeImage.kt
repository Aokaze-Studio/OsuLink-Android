/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.SubcomposeAsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.core.image.RemoteImageCache
import net.aokaze.osulink.core.util.formatAchievedDate
import net.aokaze.osulink.data.model.BadgeDto

@Composable
fun BadgeImage(
    badge: BadgeDto,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = badge.imageUrl,
            contentDescription = badge.description,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp)),
            error = {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    modifier = Modifier.size(size * 0.6f),
                )
            },
            onSuccess = { state ->
                RemoteImageCache.put(
                    badge.imageUrl,
                    state.result.drawable?.toBitmap()?.asImageBitmap(),
                )
            },
        )
    }
}

@Composable
fun BadgeDetailDialog(
    badge: BadgeDto,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState(
        initialValue = RemoteImageCache.peek(badge.imageUrl),
        badge.imageUrl,
    ) {
        if (value != null) return@produceState
        val request = ImageRequest.Builder(context)
            .data(badge.imageUrl)
            .memoryCacheKey(badge.imageUrl)
            .build()
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                context.imageLoader.execute(request).drawable?.toBitmap()?.asImageBitmap()
            }.getOrNull()
        }
        RemoteImageCache.put(badge.imageUrl, loaded)
        value = loaded
    }

    ItemDetailDialog(
        title = null,
        description = badge.description,
        dateText = badge.awardedAt
            ?.takeIf { it.isNotEmpty() }
            ?.let { formatAchievedDate(it, context.resources) },
        achieved = true,
        onDismiss = onDismiss,
        imageContent = {
            val ready = bitmap
            if (ready != null) {
                Image(
                    bitmap = ready,
                    contentDescription = badge.description,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(100.dp),
                )
            } else {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    modifier = Modifier.size(60.dp),
                )
            }
        },
    )
}
