/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.aokaze.osulink.OsuLinkApp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.osuPink
import net.aokaze.osulink.data.bridge.PairedBridge

private val PillWidth = 136.dp
private val PillHeight = 30.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BridgeStatusPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val repository = remember(context) {
        (context.applicationContext as OsuLinkApp).container.bridgeRepository
    }
    val pairing by repository.pairing.collectAsStateWithLifecycle()
    val online by repository.online.collectAsStateWithLifecycle()

    val connected = pairing != null && online == true

    var lastBridge by remember { mutableStateOf<PairedBridge?>(pairing) }
    LaunchedEffect(pairing) {
        if (pairing != null) lastBridge = pairing
    }
    val bridge = pairing ?: lastBridge

    val colorScheme = MaterialTheme.colorScheme
    val statusColor = osuPink(context)

    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = connected && bridge != null,

            enter = expandHorizontally(
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                expandFrom = Alignment.CenterHorizontally,
            ) + fadeIn(tween(150)) + scaleIn(
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                initialScale = 0.82f,
            ),

            exit = shrinkHorizontally(
                animationSpec = tween(150, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.CenterHorizontally,
            ) + fadeOut(tween(120)) + scaleOut(
                animationSpec = tween(150, easing = FastOutSlowInEasing),
                targetScale = 0.85f,
            ),
        ) {
            bridge?.let { device ->
                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(50),
                    color = colorScheme.surfaceContainerHighest.copy(alpha = 0.97f),
                    contentColor = colorScheme.onSurface,
                    shadowElevation = 6.dp,
                    tonalElevation = 2.dp,
                    modifier = Modifier.width(PillWidth).height(PillHeight),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            device.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier
                                .weight(1f)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    velocity = 24.dp,
                                ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.bridge_pill_online),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = statusColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
