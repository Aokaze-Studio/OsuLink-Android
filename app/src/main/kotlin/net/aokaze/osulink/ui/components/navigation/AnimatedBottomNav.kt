/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic

data class BottomNavItem(
    val iconRes: Int,
    val selectedIconRes: Int,
    val label: String,
)

private class NotchBarShape(
    private val cornerRadius: Dp = BarCorner,
    private val notchRadius: Dp = NotchRadius,
    private val notchCenterY: Dp = FabDrop,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val corner = with(density) { cornerRadius.toPx() }
        val notch = with(density) { notchRadius.toPx() }
        val notchY = with(density) { notchCenterY.toPx() }

        val bar = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height),
                    topLeft = CornerRadius(corner, corner),
                    topRight = CornerRadius(corner, corner),
                    bottomRight = CornerRadius(0f, 0f),
                    bottomLeft = CornerRadius(0f, 0f),
                ),
            )
        }

        val cradle = Path().apply {
            addOval(
                Rect(
                    center = Offset(size.width / 2f, notchY),
                    radius = notch,
                ),
            )
        }

        return Outline.Generic(Path.combine(PathOperation.Difference, bar, cradle))
    }
}

@Composable
fun AnimatedBottomNav(
    currentIndex: Int,
    onTap: (Int) -> Unit,
    items: List<BottomNavItem>,
    modifier: Modifier = Modifier,
    fabAlpha: Float = 1f,
    onSearchClick: () -> Unit = {},
    onSearchFabCenter: (Offset) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val notchShape = remember { NotchBarShape() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight)
                .shadow(8.dp, notchShape, clip = false)
                .clip(notchShape)
                .background(colorScheme.surfaceVariant)
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    onClick = {},
                ),
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                items.take(2).forEachIndexed { idx, item ->
                    NavItem(
                        item = item,
                        isSelected = idx == currentIndex,
                        onClick = { onTap(idx) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Box(Modifier.width(NotchDiameter + 4.dp))
                items.drop(2).forEachIndexed { i, item ->
                    val idx = i + 2
                    NavItem(
                        item = item,
                        isSelected = idx == currentIndex,
                        onClick = { onTap(idx) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = FabOffset)
                .size(FabDiameter)
                .alpha(fabAlpha)

                .onGloballyPositioned { coords -> onSearchFabCenter(coords.boundsInRoot().center) }
                .shadow(8.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(colorResource(R.color.osu_pink))
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    onClick = {
                        Haptic.perform(context, Haptic.Tap)
                        onSearchClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_osu_nav_search),
                contentDescription = stringResource(R.string.search_title),
                tint = colorResource(R.color.osu_white),
                modifier = Modifier.size(30.dp),
            )
        }
    }
}
