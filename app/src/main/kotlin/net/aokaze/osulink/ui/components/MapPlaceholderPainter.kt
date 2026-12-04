/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import net.aokaze.osulink.R

@Composable
fun rememberMapPlaceholderPainter(size: Dp = 56.dp): Painter =
    painterResource(id = R.drawable.no_background_maps)

@Composable
fun MapCoverImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val placeholder = rememberMapPlaceholderPainter()
    if (url.isNullOrBlank()) {
        Image(
            painter = placeholder,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale,
        )
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier,
            error = placeholder,
        )
    }
}

@Composable
fun rememberAvatarPlaceholderPainter(): Painter =
    painterResource(id = R.drawable.no_avatars)
