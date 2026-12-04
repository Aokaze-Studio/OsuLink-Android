/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.feature.home.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import net.aokaze.osulink.R
import net.aokaze.osulink.core.haptics.Haptic
import net.aokaze.osulink.core.links.Links
import net.aokaze.osulink.core.links.openInCustomTab
import net.aokaze.osulink.core.refresh.RootRefresh
import net.aokaze.osulink.feature.auth.AuthStatus
import net.aokaze.osulink.feature.auth.AuthViewModel
import net.aokaze.osulink.feature.home.DashboardViewModel
import net.aokaze.osulink.ui.components.ConfirmDialog
import net.aokaze.osulink.ui.components.ErrorState
import net.aokaze.osulink.ui.components.HeaderDivider
import net.aokaze.osulink.ui.components.OsuSpinner
import net.aokaze.osulink.ui.components.ScreenTitle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onOpenProfile: (Int) -> Unit,
    dashboardViewModel: DashboardViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dashState by dashboardViewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    var refreshing by remember { mutableStateOf(false) }
    var showEditProfileConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    if (state.status == AuthStatus.ERROR && state.user == null) {
        ErrorState(
            message = state.errorMessage ?: stringResource(R.string.error_retry_title),
            onRetry = { RootRefresh.request() },
        )
        return
    }

    val user = state.user
    if (user == null) {
        if (state.status == AuthStatus.INITIAL || state.status == AuthStatus.AUTHENTICATING) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                OsuSpinner()
            }
            return
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.maps_login_needed),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }

    LaunchedEffect(user.id) {
        dashboardViewModel.load()
    }

    val onRefresh: () -> Unit = {
        if (!refreshing) {
            scope.launch {
                refreshing = true
                viewModel.refreshUser()
                dashboardViewModel.refresh()
                refreshing = false
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        ScreenTitle(
                            iconRes = R.drawable.ic_osu_home,
                            title = stringResource(R.string.nav_dashboard),
                        )
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.dashboard_refresh),
                            )
                        }

                        Box {
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = { menuExpanded = true },
                                        onLongClick = {
                                            Haptic.perform(context, Haptic.LongPress)
                                            onOpenProfile(user.id)
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = user.avatarUrl,
                                    contentDescription = stringResource(R.string.dashboard_profile_picture),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.dp,
                                            color = colorScheme.primary.copy(alpha = 0.5f),
                                            shape = CircleShape,
                                        ),
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                offset = DpOffset(x = 0.dp, y = 12.dp),
                                shape = RoundedCornerShape(14.dp),
                                containerColor = colorScheme.surfaceContainerHigh,
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.dashboard_my_profile)) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenProfile(user.id)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.dashboard_edit)) },
                                    onClick = {
                                        menuExpanded = false
                                        showEditProfileConfirm = true
                                    },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.settings_logout_button),
                                            color = colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showLogoutConfirm = true
                                    },
                                )
                            }
                        }
                    },
                )
                HeaderDivider()
            }
        },
    ) { innerPadding ->
        if (dashState.error != null && dashState.news.isEmpty()) {
            ErrorState(
                message = dashState.error!!,
                onRetry = { dashboardViewModel.refresh() },
                isLoading = dashState.newsLoading,
                modifier = Modifier.padding(innerPadding),
            )
        } else if (refreshing) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                OsuSpinner(size = 48.dp)
            }
        } else {
            DashboardContent(
                dashboardState = dashState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }

    if (showEditProfileConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.dashboard_edit_profile_title),
            text = stringResource(R.string.dashboard_edit_profile_confirm),
            confirmLabel = stringResource(R.string.dashboard_edit_profile_yes),
            dismissLabel = stringResource(R.string.dashboard_edit_profile_no),
            confirmColor = colorScheme.primary,
            confirmContentColor = colorScheme.onPrimary,
            onConfirm = {
                showEditProfileConfirm = false
                runCatching {
                    openInCustomTab(
                        context = context,
                        colorScheme = colorScheme,
                        url = Links.accountEditPage(),
                    )
                }
            },
            onDismiss = { showEditProfileConfirm = false },
        )
    }

    if (showLogoutConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.settings_logout_title),
            text = stringResource(R.string.settings_logout_confirm),
            confirmLabel = stringResource(R.string.settings_logout_button),
            dismissLabel = stringResource(R.string.settings_cancel),
            confirmColor = colorScheme.error,
            confirmContentColor = colorScheme.onError,
            onConfirm = {
                showLogoutConfirm = false
                viewModel.logout()
            },
            onDismiss = { showLogoutConfirm = false },
        )
    }
}
