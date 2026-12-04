/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import net.aokaze.osulink.R
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.core.links.openInCustomTab
import net.aokaze.osulink.data.model.NewsPostDto

private const val EventPageCount = 6
private const val EventAutoScrollMs = 7_000L

@Composable
internal fun FeaturedNewsCard(post: NewsPostDto) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerHighest)
            .clickable { openInCustomTab(context, colorScheme, Links.newsPost(post.slug)) },
    ) {
        AsyncImage(
            model = post.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.02f),
                            Color.Black.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.dashboard_news_featured),
                    color = colorScheme.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                post.formattedDate?.let { date ->
                    Text(
                        "  •  $date",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                post.title,
                color = Color.White,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            post.preview?.takeIf { it.isNotBlank() }?.let { preview ->
                Spacer(Modifier.height(5.dp))
                Text(
                    preview,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(7.dp))
            NewsMeta(
                post = post,
                contentColor = Color.White.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
internal fun NewsGridCard(
    post: NewsPostDto,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.clickable {
            openInCustomTab(context, colorScheme, Links.newsPost(post.slug))
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.surfaceContainerHighest),
        ) {
            AsyncImage(
                model = post.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            post.title,
            color = colorScheme.onSurface,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        post.formattedDate?.let { date ->
            Text(
                date,
                color = colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
internal fun NewsListRow(post: NewsPostDto) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { openInCustomTab(context, colorScheme, Links.newsPost(post.slug)) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = post.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 96.dp, height = 68.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceContainerHighest),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                post.title,
                color = colorScheme.onSurface,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            post.preview?.takeIf { it.isNotBlank() }?.let { preview ->
                Spacer(Modifier.height(3.dp))
                Text(
                    preview,
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            NewsMeta(post)
        }
    }
}

@Composable
private fun NewsMeta(
    post: NewsPostDto,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        post.formattedDate?.let { date ->
            Text(
                date,
                color = contentColor,
                fontSize = 10.sp,
            )
        }
        post.author?.takeIf { it.isNotBlank() }?.let { author ->
            post.formattedDate?.let {
                Text(
                    "  •  ",
                    color = contentColor,
                    fontSize = 10.sp,
                )
            }
            Text(
                author,
                color = contentColor,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun NewsFooterButton() {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    FilledTonalButton(
        onClick = { openInCustomTab(context, colorScheme, Links.newsPage) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(
            stringResource(R.string.dashboard_news_read_all),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            Icons.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
    }
}
