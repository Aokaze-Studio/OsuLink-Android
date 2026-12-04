/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.core.util.buildShareText
import net.aokaze.osulink.data.medal.MedalService
import net.aokaze.osulink.feature.cardgen.ui.CardGenScreen
import net.aokaze.osulink.feature.profile.ProfileViewModel
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.EmptySection
import net.aokaze.osulink.ui.components.MonthlyPlaycountCard
import net.aokaze.osulink.ui.components.preview.PreviewErrorScreen
import net.aokaze.osulink.ui.components.preview.PreviewLoadingScreen
import net.aokaze.osulink.ui.components.preview.PreviewScaffold
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider as SectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle as SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: Int,
    onBack: () -> Unit,
    onOpenBeatmapDetail: (Int) -> Unit = {},
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(userId) {
        viewModel.load(userId)
    }

    if (state.isLoading) {
        PreviewLoadingScreen(onBack = onBack)
        return
    }

    if (state.error != null || state.user == null) {
        PreviewErrorScreen(
            message = state.error ?: stringResource(R.string.error_generic),
            onBack = onBack,
            onRetry = { viewModel.load(userId) },
            retrying = state.isLoading,
        )
        return
    }

    val user = state.user!!
    val stats = user.statistics
    val coverUrl = user.cover?.url

    val medalGroups = remember(user.achievements) {
        val achievedIds = user.achievements.mapNotNull { it.medal?.achievementId ?: it.achievementId }.toSet()
        val achievedSlugs = user.achievements.mapNotNull { it.medal?.slug }.toSet()
        val achievedAtById = user.achievements.mapNotNull { um ->
            val id = um.medal?.achievementId ?: um.achievementId
            id?.let { idv -> um.achievedAt?.let { idv to it } }
        }.toMap()
        MedalService.buildGroupedMedalDisplay(achievedIds, achievedSlugs, achievedAtById)
    }
    val medalItems = remember(medalGroups) { medalGroups.flatMap { it.second } }
    val medalAchievedCount = remember(medalItems) { medalItems.count { it.achieved } }
    val medalColumns = medalGridColumns()

    var generatorOpen by remember { mutableStateOf(false) }

    var fabCenter by remember { mutableStateOf(Offset.Zero) }
    var layerSizePx by remember { mutableStateOf(IntSize.Zero) }
    val morphOrigin = remember(fabCenter, layerSizePx) {
        if (layerSizePx.width > 0 && layerSizePx.height > 0) {
            TransformOrigin(
                pivotFractionX = (fabCenter.x / layerSizePx.width).coerceIn(0f, 1f),
                pivotFractionY = (fabCenter.y / layerSizePx.height).coerceIn(0f, 1f),
            )
        } else {
            TransformOrigin.Center
        }
    }
    val layerCorner by animateDpAsState(
        targetValue = if (generatorOpen) 0.dp else 28.dp,
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "cardgenCorner",
    )

    val context = LocalContext.current
    val guard = rememberClickGuard()
    val shareProfile: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    buildShareText(
                        name = user.username ?: context.getString(R.string.profile_share),
                        url = Links.userPage(userId),
                    ),
                )
            }
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.profile_share)),
            )
        }
        Unit
    }

    Box {
        PreviewScaffold(
            onBack = onBack,
            bottomPadding = 0.dp,
            floatingActionButton = {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.osu_pink))
                        .clickable { generatorOpen = true }
                        .onGloballyPositioned {
                            fabCenter = it.boundsInRoot().center
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Badge,
                        contentDescription = stringResource(R.string.cardgen_fab),
                        tint = colorResource(R.color.osu_white),
                    )
                }
            },
            actions = {
                IconButton(onClick = {
                    if (guard()) {
                        Haptic.perform(context, Haptic.Tap)
                        viewModel.refresh(userId)
                    }
                }) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.dashboard_refresh),
                        tint = Color.White,
                    )
                }
                IconButton(onClick = {
                    if (guard()) {
                        Haptic.perform(context, Haptic.Tap)
                        shareProfile()
                    }
                }) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.profile_share),
                        tint = Color.White,
                    )
                }
            },
        ) {
            item {
                    ProfileCover(
                        user = user,
                        coverUrl = coverUrl,
                    )
                }

            if (user.badges.isNotEmpty()) {
                item {
                    ProfileBadgesStrip(user.badges)
                }
            }

            if (stats != null) {
                item {
                    MiniStatsGrid(stats)
                }

                (stats.rankHistory ?: user.rankHistory)?.data
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { history ->
                        item {
                            RankHistoryCard(history)
                        }
                    }

                item {
                    ProfileProgressCard(stats)
                }

                item {
                    DetailedStatsCard(stats)
                }

                stats.gradeCounts?.let { grades ->
                    if (grades.ss + grades.ssh + grades.s + grades.sh + grades.a > 0) {
                        item {
                            GradeCountsCard(grades)
                        }
                    }
                }

                if (user.monthlyPlaycounts.isNotEmpty()) {
                    item { SectionDivider() }
                    item {
                        MonthlyPlaycountCard(
                            monthly = user.monthlyPlaycounts,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            flat = true,
                        )
                    }
                }
            }

            if (user.groups.isNotEmpty()) {
                item {
                    GroupsCard(user.groups)
                }
            }

            if (user.playstyle.isNotEmpty()) {
                item {
                    PlaystyleCard(user.playstyle)
                }
            }

            item {
                MedalHeaderCard(
                    achievedCount = medalAchievedCount,
                    totalCount = medalItems.size,
                )
            }
            if (medalItems.isEmpty()) {
                item {
                    EmptySection(
                        icon = Icons.Rounded.MilitaryTech,
                        text = stringResource(R.string.profile_no_medals),
                    )
                }
            } else {
                medalGroups.forEach { (groupName, groupItems) ->
                    item(key = "medal_group_$groupName") {
                        MedalGroupHeader(
                            name = groupName,
                            achieved = groupItems.count { it.achieved },
                            total = groupItems.size,
                        )
                    }
                    items(
                        groupItems.chunked(medalColumns),
                        key = { row -> "medal_${groupName}_${row.firstOrNull()?.medal?.slug}" },
                    ) { rowItems ->
                        MedalGridRow(rowItems, medalColumns)
                    }
                }
            }

            item {
                KudosuCard(user)
            }

            if (state.bestScores.isNotEmpty()) {
                item {
                    BestScoresCard(state.bestScores, onOpenBeatmapDetail)
                }
            }

            if (state.mostPlayed.isNotEmpty()) {
                item {
                    MostPlayedCard(state.mostPlayed, onOpenBeatmapDetail)
                }
            }

            item { SectionDivider() }
            item { Spacer(Modifier.height(80.dp)) }
        }

    AnimatedVisibility(
        visible = generatorOpen,
        enter = scaleIn(
            initialScale = 0.1f,
            animationSpec = tween(380, easing = FastOutSlowInEasing),
            transformOrigin = morphOrigin,
        ) + fadeIn(tween(220)),
        exit = scaleOut(
            targetScale = 0.1f,
            animationSpec = tween(320),
            transformOrigin = morphOrigin,
        ) + fadeOut(tween(180)),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .onSizeChanged { layerSizePx = it }
                .clip(RoundedCornerShape(layerCorner)),
        ) {
            CardGenScreen(
                userId = userId,
                user = user,
                onClose = { generatorOpen = false },
            )
        }
    }

    BackHandler(enabled = generatorOpen) { generatorOpen = false }
    }
}
