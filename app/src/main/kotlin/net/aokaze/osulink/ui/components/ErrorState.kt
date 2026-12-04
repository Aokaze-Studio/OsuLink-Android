/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import net.aokaze.osulink.R

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    icon: ImageVector = Icons.Rounded.CloudOff,
    accentColor: Color = MaterialTheme.colorScheme.error,
    buttonColor: Color = MaterialTheme.colorScheme.primary,
    buttonContentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(44.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = accentColor,
            )
            Spacer(Modifier.height(18.dp))
            RetryButton(
                isLoading = isLoading,
                onClick = onRetry,
                color = buttonColor,
                contentColor = buttonContentColor,
            )
        }
    }
}

@Composable
fun RetryButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    timeoutMillis: Long = 10_000,
) {
    val colorScheme = MaterialTheme.colorScheme

    var timedOut by remember { mutableStateOf(false) }
    LaunchedEffect(isLoading) {
        if (isLoading) {
            timedOut = false
            delay(timeoutMillis)
            if (isLoading) timedOut = true
        }
    }
    val loading = isLoading && !timedOut
    val container = if (loading) colorScheme.onSurface.copy(alpha = 0.12f) else color

    Surface(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = if (loading) {
            colorScheme.onSurface.copy(alpha = 0.38f)
        } else {
            contentColor
        },
        modifier = modifier.heightIn(min = 46.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .trianglesLine(alpha = 0.4f, scaleAdjust = 0.35f, spawnRatio = 2.5f),
        ) {
            Row(
                modifier = Modifier
                    .widthIn(min = 148.dp)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (timedOut) stringResource(R.string.retrying) else stringResource(R.string.try_again),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )

                if (loading) {
                    Spacer(Modifier.width(8.dp))
                    OsuSpinner(size = 20.dp)
                }
            }
        }
    }
}
