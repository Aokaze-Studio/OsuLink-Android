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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import net.aokaze.osulink.ui.components.carousel.AutoScrollPager

private const val EventPageCount = 6
private const val EventAutoScrollMs = 7_000L

@Composable
internal fun DashboardEventPager(posts: List<NewsPostDto>) {
    val events = remember(posts) {
        posts.filter { it.isEvent && it.slug.isNotBlank() }.take(EventPageCount)
    }

    if (events.isEmpty()) return

    AutoScrollPager(
        pageCount = events.size,
        height = 196.dp,
        intervalMs = EventAutoScrollMs,
    ) { page ->
        EventBanner(post = events[page])
    }
}

@Composable
private fun EventBanner(post: NewsPostDto) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .padding(horizontal = 12.dp)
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
                            Color.Black.copy(alpha = 0.05f),
                            Color.Black.copy(alpha = 0.8f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.dashboard_event_label),
                    color = colorScheme.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                post.formattedDate?.let { date ->
                    Text(
                        "  •  $date",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                post.title,
                color = Color.White,
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            post.preview?.takeIf { it.isNotBlank() }?.let { preview ->
                Spacer(Modifier.height(3.dp))
                Text(
                    preview,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
