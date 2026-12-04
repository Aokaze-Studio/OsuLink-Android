/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R
import net.aokaze.osulink.feature.home.DashboardUiState
import net.aokaze.osulink.ui.components.SectionFlag

@Composable
internal fun DashboardContent(
    dashboardState: DashboardUiState,
    modifier: Modifier = Modifier,
) {
    val articles = remember(dashboardState.news) {
        dashboardState.news.filter { it.slug.isNotBlank() && !it.isEvent }
    }
    val gridArticles = remember(articles) { articles.drop(1).take(4) }
    val listArticles = remember(articles) { articles.drop(5) }
    val gridRows = remember(gridArticles) { gridArticles.chunked(2) }
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        state = rememberLazyListState(),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
    ) {
        item(key = "eventPager") {
            DashboardEventPager(dashboardState.news)
        }

        if (articles.isNotEmpty()) {
            item(key = "newsTitle") {
                SectionFlag(
                    stringResource(R.string.dashboard_news_section),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }

            item(key = "featured") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
                ) {
                    FeaturedNewsCard(articles.first())
                }
            }

            items(
                items = gridRows,
                key = { row -> "grid-${row.first().id}" },
            ) { rowPosts ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowPosts.forEach { post ->
                        NewsGridCard(
                            post = post,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowPosts.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (listArticles.isNotEmpty()) {
                item(key = "newsList") {
                    Column(Modifier.fillMaxWidth()) {
                        listArticles.forEachIndexed { index, post ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                )
                            }
                            NewsListRow(post)
                        }
                    }
                }
            }

            item(key = "newsFooter") {
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    NewsFooterButton()
                }
            }
        }

        item(key = "bottomSpacer") { Spacer(Modifier.height(8.dp)) }
    }
}
