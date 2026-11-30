/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.search.ui

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.core.util.buildShareText
import net.aokaze.osulink.data.model.SkinDto
import net.aokaze.osulink.feature.search.SkinDetailViewModel
import net.aokaze.osulink.feature.search.SkinDownloadPhase
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.BridgeActionButton
import net.aokaze.osulink.ui.components.BridgeDockState
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.preview.PreviewScaffold
import net.aokaze.osulink.ui.components.preview.PreviewSectionDivider
import net.aokaze.osulink.ui.components.preview.PreviewSectionTitle
import net.aokaze.osulink.ui.components.rememberBridgeOnline

@Composable
fun SkinDetailScreen(
    skin: SkinDto,
    onBack: () -> Unit,
    onOpenPairing: () -> Unit,
    viewModel: SkinDetailViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pairing by viewModel.pairing.collectAsStateWithLifecycle()
    val detail = state.detail
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val guard = rememberClickGuard()

    LaunchedEffect(skin.slug) {
        viewModel.load(skin)
    }

    val shareSkin: () -> Unit = {
        runCatching {
            val name = detail?.summary?.name ?: skin.name
            val author = detail?.creator ?: skin.author
            val authorUrl = skin.authorSlug?.let { "https://osuskins.org/author/$it/" }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, buildShareText(name, skin.detailUrl, author, authorUrl))
            }
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.skin_detail_share)),
            )
        }
    }

    val canDownload = detail?.downloadUrl != null
    val busy = state.phase == SkinDownloadPhase.RESOLVING ||
        state.phase == SkinDownloadPhase.DOWNLOADING ||
        state.phase == SkinDownloadPhase.IMPORTING
    val bridgeOnline = rememberBridgeOnline(pairing)

    var importAcknowledged by remember { mutableStateOf(false) }
    LaunchedEffect(state.phase) {
        if (state.phase == SkinDownloadPhase.IMPORTED) {
            importAcknowledged = false
            delay(3_000)
            importAcknowledged = true
        } else {
            importAcknowledged = false
        }
    }

    val bridgeDockState = when {
        pairing == null -> BridgeDockState.PAIR
        bridgeOnline == false -> BridgeDockState.DISCONNECTED
        state.phase == SkinDownloadPhase.RESOLVING ||
            state.phase == SkinDownloadPhase.DOWNLOADING -> BridgeDockState.DOWNLOADING
        state.phase == SkinDownloadPhase.READY -> BridgeDockState.EXPORT
        state.phase == SkinDownloadPhase.IMPORTING -> BridgeDockState.IMPORTING
        state.phase == SkinDownloadPhase.IMPORTED ->
            if (importAcknowledged) BridgeDockState.EXPORT else BridgeDockState.DONE
        else -> BridgeDockState.DOWNLOAD
    }

    val smoothBridgeProgress by animateFloatAsState(
        targetValue = if (state.phase == SkinDownloadPhase.DOWNLOADING) state.progress else 0f,
        animationSpec = tween(700, easing = LinearEasing),
        label = "skinBridgeProgressRing",
    )

    PreviewScaffold(
        onBack = onBack,
        bottomPadding = 104.dp,
        actions = {
            IconButton(onClick = {
                if (guard()) {
                    Haptic.perform(context, Haptic.Tap)
                    viewModel.load(skin, true)
                }
            }) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.skin_detail_reload),
                    tint = Color.White,
                )
            }
            IconButton(onClick = {
                if (guard()) {
                    Haptic.perform(context, Haptic.Tap)
                    shareSkin()
                }
            }) {
                Icon(
                    Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.skin_detail_share),
                    tint = Color.White,
                )
            }
        },
        dock = {
            BridgeActionButton(
                state = bridgeDockState,
                progress = smoothBridgeProgress,
                enabled = canDownload && detail != null && !busy,
                onClick = {
                    if (!guard()) return@BridgeActionButton
                    Haptic.perform(context, Haptic.Tap)
                    when {
                        pairing == null -> onOpenPairing()
                        bridgeOnline == false -> onOpenPairing()
                        detail != null && state.phase == SkinDownloadPhase.READY ->
                            viewModel.importToGame()
                        !busy -> viewModel.download()
                    }
                },
            )
        },
        content = {
            item {
                SkinHero(
                    imageUrl = detail?.previewUrl ?: skin.previewUrl,
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                )
            }
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = detail?.summary?.name ?: skin.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(
                            R.string.skin_detail_by,
                            detail?.creator ?: skin.author
                                ?: stringResource(R.string.common_unknown),
                        ),
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (state.loading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OsuSpinner(size = 18.dp, withBox = false)
                        Text(
                            text = stringResource(R.string.skin_detail_loading),
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            state.error?.let { error ->
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = error,
                            color = colorScheme.error,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            detail?.let { skinDetail ->
                item {
                    PreviewSectionDivider()
                    PreviewSectionTitle(stringResource(R.string.skin_detail_stats))
                    SkinStats(skinDetail)
                }
                item {
                    SkinInfoSection(skinDetail)
                }
                item {
                    PreviewSectionDivider()
                    PreviewSectionTitle(stringResource(R.string.skin_detail_tags))
                    SkinTags(skinDetail)
                }
                state.message?.let { message ->
                    item {
                        PreviewSectionDivider()
                        Text(
                            text = message,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            color = if (state.phase == SkinDownloadPhase.ERROR) {
                                colorScheme.error
                            } else {
                                colorScheme.onSurfaceVariant
                            },
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
    )
}
