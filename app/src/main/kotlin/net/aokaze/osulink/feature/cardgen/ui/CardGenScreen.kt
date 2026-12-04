/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.cardgen.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.feature.cardgen.CardGenViewModel
import net.aokaze.osulink.feature.cardgen.CardShare
import net.aokaze.osulink.feature.cardgen.TEMPLATE_MINI
import net.aokaze.osulink.feature.cardgen.TEMPLATE_SKILLS
import net.aokaze.osulink.feature.cardgen.TEMPLATE_STATS
import net.aokaze.osulink.rememberClickGuard
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle
import net.aokaze.osulink.ui.components.trianglesLine
import net.aokaze.osulink.widget.WidgetMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardGenScreen(
    userId: Int,
    user: UserDto,
    onClose: () -> Unit,
    viewModel: CardGenViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val guard = rememberClickGuard(800L)
    var sharing by remember { mutableStateOf(false) }

    LaunchedEffect(userId, user.id) { viewModel.init(userId, user) }

    val isMini = state.template == TEMPLATE_MINI
    val ratio = if (isMini) 800f / 240f else 1100f / 640f

    Box(
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.cardgen_dark))

            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            },
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()

                .systemBarsPadding()
                .padding(vertical = 12.dp),
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cardgen_close),

                        tint = Color.White,
                    )
                }
                ScreenTitle(
                    iconRes = R.drawable.ic_osu_artists,
                    title = stringResource(R.string.cardgen_title),
                    textColor = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorResource(R.color.cardgen_dark_alt)),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = state.bitmap,
                        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
                        label = "cardPreview",
                    ) { bmp ->
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.cardgen_preview),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                            )
                        } else {
                            OsuSpinner(size = 36.dp)
                        }
                    }
                    if (state.isLoading && state.bitmap != null) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            OsuSpinner(size = 26.dp, withBox = false)
                        }
                    }
                }

                state.error?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        message,
                        color = colorScheme.error,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.height(20.dp))

                CardGenLabel(stringResource(R.string.cardgen_mode))
                Spacer(Modifier.height(8.dp))
                CardGenDropdown(
                    value = WidgetMode.displayName(state.mode),
                    options = WidgetMode.ALL.map { WidgetMode.displayName(it) to it },
                    selected = state.mode,
                    onSelect = viewModel::setMode,
                )

                Spacer(Modifier.height(16.dp))

                CardGenLabel(stringResource(R.string.cardgen_template))
                Spacer(Modifier.height(8.dp))
                CardGenDropdown(
                    value = when (state.template) {
                        TEMPLATE_SKILLS -> stringResource(R.string.cardgen_template_skills)
                        TEMPLATE_MINI -> stringResource(R.string.cardgen_template_mini)
                        else -> stringResource(R.string.cardgen_template_stats)
                    },
                    options = listOf(
                        stringResource(R.string.cardgen_template_stats) to TEMPLATE_STATS,
                        stringResource(R.string.cardgen_template_skills) to TEMPLATE_SKILLS,
                        stringResource(R.string.cardgen_template_mini) to TEMPLATE_MINI,
                    ),
                    selected = state.template,
                    onSelect = viewModel::setTemplate,
                )

                Spacer(Modifier.weight(1f))

                Surface(
                    onClick = {
                        if (sharing || !guard()) return@Surface
                        Haptic.perform(context, Haptic.Tap)
                        sharing = true
                        scope.launch {
                            try {
                                val uri = viewModel.prepareShare()
                                uri?.let { CardShare.share(context, it) }
                            } finally {
                                sharing = false
                            }
                        }
                    },
                    enabled = state.bitmap != null,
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
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.cardgen_complete),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
