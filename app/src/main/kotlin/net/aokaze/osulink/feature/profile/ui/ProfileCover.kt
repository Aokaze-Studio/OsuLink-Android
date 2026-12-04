/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import net.aokaze.osulink.R
import net.aokaze.osulink.core.theme.OsuColors
import net.aokaze.osulink.core.util.parseHexColor
import net.aokaze.osulink.data.model.UserDto
import net.aokaze.osulink.ui.components.CountryFlagImage
import net.aokaze.osulink.ui.components.SupporterBadge
import net.aokaze.osulink.ui.components.preview.PreviewHero

@Composable
internal fun ProfileCover(
    user: UserDto,
    coverUrl: String?,
) {
    val colorScheme = MaterialTheme.colorScheme
    val profileColor = remember(user.profileColour) {
        parseHexColor(user.profileColour)
    }
    val stats = user.statistics

    PreviewHero(imageUrl = coverUrl) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Bottom,
            ) {

                Text(
                    user.username ?: stringResource(R.string.common_unknown),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = profileColor ?: colorScheme.onSurface,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))

                val largeDpi = LocalDensity.current.density > 2f
                if (largeDpi) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            user.countryCode?.let { code ->
                                CountryFlagImage(countryCode = code, size = 16.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    code,
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                "#${user.id}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (user.isOnline) OsuColors.green else OsuColors.gray),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                stringResource(if (user.isOnline) R.string.profile_online else R.string.profile_offline),
                                fontSize = 13.sp,
                                color = colorScheme.onSurfaceVariant,
                            )
                            if (user.isSupporter) {
                                Spacer(Modifier.width(8.dp))
                                SupporterBadge(supportLevel = user.supportLevel, height = 14.dp)
                            }
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        user.countryCode?.let { code ->
                            CountryFlagImage(countryCode = code, size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                code,
                                fontSize = 13.sp,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            "#${user.id}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (user.isOnline) OsuColors.green else OsuColors.gray),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(if (user.isOnline) R.string.profile_online else R.string.profile_offline),
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant,
                        )
                        if (user.isSupporter) {
                            Spacer(Modifier.width(8.dp))
                            SupporterBadge(supportLevel = user.supportLevel, height = 14.dp)
                        }
                    }
                }
                user.joinDate?.let {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(R.string.profile_joined, it.take(10)),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
            stats?.globalRank?.let { rank ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "#$rank",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                        ),
                    )
                    Text(
                        stringResource(R.string.profile_global),
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(colorScheme.outlineVariant.copy(alpha = 0.4f)),
        )
    }
}
