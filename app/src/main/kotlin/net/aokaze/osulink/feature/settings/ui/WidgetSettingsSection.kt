/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.settings.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.core.util.GameModes
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.trianglesLine
import net.aokaze.osulink.widget.WidgetKind
import net.aokaze.osulink.widget.WidgetMode
import net.aokaze.osulink.widget.WidgetPreviewRenderer

private val WidgetCorner = 8.dp

@Composable
fun WidgetSettingsScreen(
    kind: WidgetKind,
    initialMode: String,
    initialLayout: String,
    onModeChange: (String) -> Unit,
    onLayoutChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var mode by remember { mutableStateOf(initialMode) }
    var layout by remember { mutableStateOf(initialLayout) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.beatmap_back),
                    tint = colorScheme.onSurface,
                )
            }
            ScreenTitle(
                iconRes = R.drawable.ic_osu_settings,
                title = stringResource(R.string.settings_widget_edit_title),
                modifier = Modifier.weight(1f),
            )
        }
        HeaderDivider()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.settings_widget_edit_desc),
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant,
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

            Spacer(Modifier.height(24.dp))
        }

        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(50),
            color = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .trianglesLine(alpha = 0.4f, scaleAdjust = 0.35f, spawnRatio = 2.5f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.settings_widget_apply),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun WidgetPreview(kind: WidgetKind, mode: String, layout: String) {
    val context = LocalContext.current
    var bitmap by remember(kind, mode, layout) { mutableStateOf<Bitmap?>(null) }
    var finished by remember(kind, mode, layout) { mutableStateOf(false) }

    LaunchedEffect(kind, mode, layout) {
        bitmap = withContext(Dispatchers.IO) {
            WidgetPreviewRenderer.render(context, kind, mode, layout)
        }
        finished = true
    }

    val preview = bitmap
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        when {
            preview != null -> Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(preview.width.toFloat() / preview.height.toFloat()),
            )
            !finished -> Box(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentAlignment = Alignment.Center,
            ) {
                OsuSpinner(size = 28.dp)
            }
            else -> Image(
                painter = painterResource(placeholderRes(kind)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun placeholderRes(kind: WidgetKind): Int = when (kind) {
    WidgetKind.STATS -> R.drawable.widget_placeholder_stats
    WidgetKind.PP -> R.drawable.widget_placeholder_signature
    WidgetKind.PROFILE_LARGE -> R.drawable.widget_placeholder_profile_large
    WidgetKind.RECENT -> R.drawable.widget_placeholder_recent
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

@Composable
private fun ModeGrid(selected: String, onSelect: (String) -> Unit) {
    val pink = osuPink(LocalContext.current)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        WidgetMode.ALL.chunked(2).forEach { row ->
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
                                fontWeight = if (isSelected) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (isSelected) {
                                    pink
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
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
