/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale
import kotlinx.coroutines.delay
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.data.local.DataCache
import net.aokaze.osulink.data.local.WidgetDataStore
import net.aokaze.osulink.data.model.MostPlayedBeatmapDto
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.widget.WidgetMode

private val WidgetCorner = 8.dp

enum class WidgetKind {
    STATS,
    PP,
    PROFILE_LARGE,
    RECENT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetSettingsScreen(
    kind: WidgetKind,
    initialMode: String,
    initialLayout: String,
    onModeChange: (String) -> Unit,
    onLayoutChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    var mode by remember { mutableStateOf(initialMode) }
    var layout by remember { mutableStateOf(initialLayout) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_settings,
                            title = stringResource(R.string.settings_widget_edit_title),
                        )
                    },
                )
                HeaderDivider()
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {

                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.settings_widget_apply),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 40.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.settings_widget_edit_desc),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(18.dp))
            WidgetPreview(kind = kind, mode = mode, layout = layout)

            if (kind != WidgetKind.RECENT) {
                Spacer(Modifier.height(22.dp))
                SettingsLabel(
                    title = stringResource(R.string.settings_widget_mode_title),
                    desc = stringResource(R.string.settings_widget_mode_desc),
                )
                Spacer(Modifier.height(10.dp))
                ModeGrid(
                    selected = mode,
                    onSelect = { newMode ->
                        if (newMode != mode) {
                            mode = newMode
                            onModeChange(newMode)
                        }
                    },
                )
            }

            if (kind == WidgetKind.PROFILE_LARGE) {
                Spacer(Modifier.height(22.dp))
                SettingsLabel(
                    title = stringResource(R.string.settings_widget_layout),
                    desc = stringResource(R.string.settings_widget_layout_desc),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LayoutOption(
                        label = stringResource(R.string.settings_layout_stats),
                        selected = layout != "skills",
                        onClick = {
                            if (layout != "stats") {
                                layout = "stats"
                                onLayoutChange("stats")
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    LayoutOption(
                        label = stringResource(R.string.settings_layout_skills),
                        selected = layout == "skills",
                        onClick = {
                            if (layout != "skills") {
                                layout = "skills"
                                onLayoutChange("skills")
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsLabel(title: String, desc: String) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Widgets,
                contentDescription = null,
                tint = osuPink(LocalContext.current),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            desc,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class PreviewRecent(
    val title: String,
    val artist: String,
    val detail: String,
    val coverUrl: String?,
    val grade: String,
)

private data class PreviewData(
    val username: String,
    val avatarUrl: String?,
    val coverUrl: String?,
    val pp: String,
    val acc: String,
    val rank: String,
    val level: String,
    val playCount: String,
    val medals: String,
    val progress: Float,
    val recents: List<PreviewRecent>,
)

@Composable
private fun rememberPreviewData(): PreviewData {
    val context = LocalContext.current
    return remember(context) {
        val prefs = context.getSharedPreferences(WidgetDataStore.PREFS_NAME, Context.MODE_PRIVATE)
        val userId = prefs.getString(WidgetDataStore.KEY_USER_ID, null)
            ?.removePrefix("#")
            ?.toIntOrNull()
        val mostPlayed = userId
            ?.let { DataCache.get<List<MostPlayedBeatmapDto>>(DataCache.mostPlayed(it)) }
            .orEmpty()

        val grades = listOf("S", "A", "SS", "S")
        val recentItems = mostPlayed.mapNotNull { item ->
            val set = item.beatmapset ?: return@mapNotNull null
            val beatmap = item.beatmap
            val title = set.titleUnicode?.takeIf { it.isNotBlank() } ?: set.title
            val artist = set.artistUnicode?.takeIf { it.isNotBlank() } ?: set.artist
            val cover = set.covers?.card2x ?: set.covers?.card ?: set.covers?.list
            val detail = buildList {
                beatmap?.version?.takeIf { it.isNotBlank() }?.let(::add)
                beatmap?.difficultyRating?.takeIf { it > 0.0 }
                    ?.let { add("\u2605" + String.format(Locale.US, "%.2f", it)) }
                if (item.count > 0) add("${item.count}x")
            }.joinToString("  \u00b7  ")
            PreviewRecent(
                title = title,
                artist = artist,
                detail = detail.ifBlank {
                    context.getString(R.string.widget_recent_placeholder_detail)
                },
                coverUrl = cover,
                grade = grades[mostPlayed.indexOf(item) % grades.size],
            )
        }.distinctBy { it.title }.take(6)

        val recents = recentItems.ifEmpty {
            listOf(
                PreviewRecent(
                    title = prefs.getString(WidgetDataStore.KEY_RECENT_TITLE, null)
                        ?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.widget_recent_placeholder_title),
                    artist = prefs.getString(WidgetDataStore.KEY_RECENT_ARTIST, null).orEmpty(),
                    detail = prefs.getString(WidgetDataStore.KEY_RECENT_VERSION, null)
                        ?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.widget_recent_placeholder_detail),
                    coverUrl = prefs.getString(WidgetDataStore.KEY_RECENT_COVER_URL, null)
                        ?.takeIf { it.isNotBlank() },
                    grade = prefs.getString(WidgetDataStore.KEY_RECENT_GRADE, null)
                        ?.takeIf { it.isNotBlank() }
                        ?: "A",
                ),
            )
        }

        PreviewData(
            username = prefs.getString(WidgetDataStore.KEY_USERNAME, null)
                ?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.widget_username_placeholder),
            avatarUrl = prefs.getString(WidgetDataStore.KEY_AVATAR_URL, null)
                ?.takeIf { it.isNotBlank() },
            coverUrl = prefs.getString(WidgetDataStore.KEY_COVER_URL, null)
                ?.takeIf { it.isNotBlank() },
            pp = prefs.getString(WidgetDataStore.KEY_PP, null)?.takeIf { it.isNotBlank() } ?: "6,842",
            acc = prefs.getString(WidgetDataStore.KEY_ACCURACY, null)?.takeIf { it.isNotBlank() } ?: "98.42%",
            rank = prefs.getString(WidgetDataStore.KEY_GLOBAL_RANK, null)?.takeIf { it.isNotBlank() } ?: "#12,345",
            level = prefs.getInt(WidgetDataStore.KEY_LEVEL, 0).toString(),
            playCount = prefs.getString(WidgetDataStore.KEY_PLAY_COUNT, null)?.takeIf { it.isNotBlank() } ?: "0",
            medals = prefs.getString(WidgetDataStore.KEY_MEDALS_COUNT, null)?.takeIf { it.isNotBlank() } ?: "0",
            progress = prefs.getFloat(WidgetDataStore.KEY_LEVEL_PROGRESS, 0f).coerceIn(0f, 1f),
            recents = recents,
        )
    }
}

@Composable
private fun WidgetPreview(kind: WidgetKind, mode: String, layout: String) {
    val data = rememberPreviewData()
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            tick++
        }
    }
    val recent = data.recents.getOrNull(tick % data.recents.size.coerceAtLeast(1))

    val height = when (kind) {
        WidgetKind.STATS -> 158.dp
        WidgetKind.PP -> 132.dp
        WidgetKind.PROFILE_LARGE -> 186.dp
        WidgetKind.RECENT -> 96.dp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        when (kind) {
            WidgetKind.STATS -> StatsPreview(mode, data)
            WidgetKind.PP -> PpPreview(mode, data)
            WidgetKind.PROFILE_LARGE -> ProfileLargePreview(mode, layout, data)
            WidgetKind.RECENT -> recent?.let { RecentPreview(it) }
        }
    }
}

@Composable
private fun PreviewCard(
    coverUrl: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(WidgetCorner),
        color = Color(0xFF22191C),
    ) {
        Box(Modifier.fillMaxSize()) {
            if (!coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0xB3140C0F)),
                )
            }
            Box(Modifier.fillMaxSize().padding(12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun PreviewHeader(
    mode: String,
    subtitle: String,
    data: PreviewData,
    compact: Boolean = false,
) {
    val pink = osuPink(LocalContext.current)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (compact) 26.dp else 30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!data.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = data.avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp),
                )
            }
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                data.username,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
        Icon(
            painter = painterResource(GameModes.iconRes(WidgetMode.apiMode(mode))),
            contentDescription = null,
            tint = if (compact) pink else Color.White,
            modifier = Modifier.size(if (compact) 20.dp else 22.dp),
        )
    }
}

@Composable
private fun StatsPreview(mode: String, data: PreviewData) {
    val pink = osuPink(LocalContext.current)
    PreviewCard(coverUrl = data.coverUrl) {
        Column(Modifier.fillMaxSize()) {
            PreviewHeader(mode, WidgetMode.displayName(mode), data)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PreviewStat("PP", data.pp, pink)
                PreviewStat("Akurasi", data.acc, Color.White)
                PreviewStat("Rank", data.rank, Color(0xFF82B1FF))
            }
            Spacer(Modifier.height(10.dp))
            PreviewProgress(data.progress, pink)
        }
    }
}

@Composable
private fun PpPreview(mode: String, data: PreviewData) {
    val pink = osuPink(LocalContext.current)
    PreviewCard(coverUrl = data.coverUrl) {
        Column(Modifier.fillMaxSize()) {
            PreviewHeader(mode, WidgetMode.displayName(mode), data, compact = true)
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    data.pp,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "PP",
                    color = pink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PreviewStat("Global", data.rank, Color.White)
                PreviewStat("Akurasi", data.acc, Color(0xFF82B1FF))
                PreviewStat("Level", data.level, pink)
            }
        }
    }
}

@Composable
private fun ProfileLargePreview(mode: String, layout: String, data: PreviewData) {
    val pink = osuPink(LocalContext.current)
    PreviewCard(coverUrl = data.coverUrl) {
        Column(Modifier.fillMaxSize()) {
            PreviewHeader(mode, WidgetMode.displayName(mode), data)
            Spacer(Modifier.height(10.dp))
            if (layout == "skills") {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    listOf(0.85f, 0.55f, 0.7f, 0.45f, 0.6f).forEachIndexed { index, value ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((16 + 46 * value).dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (index == 0) pink else Color.White.copy(alpha = 0.25f)),
                        )
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PreviewStat("PP", data.pp, pink)
                    PreviewStat("Akurasi", data.acc, Color.White)
                    PreviewStat("Rank", data.rank, Color(0xFF82B1FF))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PreviewStat("Level", data.level, pink)
                    PreviewStat("Main", data.playCount, Color.White)
                    PreviewStat("Medali", data.medals, Color(0xFFE0A7FF))
                }
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            PreviewProgress(data.progress, pink)
        }
    }
}

@Composable
private fun RecentPreview(item: PreviewRecent) {
    val pink = osuPink(LocalContext.current)
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(WidgetCorner),
        color = Color(0xFF1B1D2A),
    ) {
        Box(Modifier.fillMaxSize()) {
            if (!item.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0x11000000), Color(0xCC000000)),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (item.artist.isBlank()) item.title else "${item.title} - ${item.artist}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.detail,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 36.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(pink.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        item.grade,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.PreviewStat(label: String, value: String, valueColor: Color) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            label,
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 9.sp,
            maxLines = 1,
        )
        Text(
            value,
            color = valueColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PreviewProgress(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = 0.12f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}

@Composable
private fun ModeGrid(selected: String, onSelect: (String) -> Unit) {
    val pink = osuPink(LocalContext.current)
    val modes = WidgetMode.ALL

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        modes.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { mode ->
                    val isSelected = mode == selected
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(mode) },
                        shape = RoundedCornerShape(WidgetCorner),
                        color = if (isSelected) {
                            pink.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.4.dp else 1.dp,
                            color = if (isSelected) {
                                pink
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(
                                    GameModes.iconRes(WidgetMode.apiMode(mode)),
                                ),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    Color.White
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                WidgetMode.displayName(mode),
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) pink else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LayoutOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pink = osuPink(LocalContext.current)
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(WidgetCorner),
        color = if (selected) {
            pink.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) {
                pink
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            },
        ),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) pink else MaterialTheme.colorScheme.onSurface,
        )
    }
}
