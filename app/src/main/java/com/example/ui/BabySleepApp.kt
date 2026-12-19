package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.model.TrackWithFavorite
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.SleepTimerBottomSheet
import com.example.ui.navigation.DownloadsRoute
import com.example.ui.navigation.FavoritesRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.MainUiState

private data class TopLevelNavItem(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any,
    val testTag: String
)

@Composable
fun BabySleepApp(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    var showSleepTimerSheet by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(uiState.player.errorMessage) {
        val msg = uiState.player.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearPlaybackError()
        }
    }

    val navItems = remember {
        listOf(
            TopLevelNavItem(
                labelRes = R.string.nav_home,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                route = HomeRoute,
                testTag = "nav_home"
            ),
            TopLevelNavItem(
                labelRes = R.string.nav_library,
                selectedIcon = Icons.Rounded.LibraryMusic,
                unselectedIcon = Icons.Outlined.LibraryMusic,
                route = LibraryRoute(),
                testTag = "nav_library"
            ),
            TopLevelNavItem(
                labelRes = R.string.nav_favorites,
                selectedIcon = Icons.Rounded.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                route = FavoritesRoute,
                testTag = "nav_favorites"
            ),
            TopLevelNavItem(
                labelRes = R.string.nav_downloads,
                selectedIcon = Icons.Rounded.CloudDownload,
                unselectedIcon = Icons.Outlined.CloudDownload,
                route = DownloadsRoute,
                testTag = "nav_downloads"
            ),
            TopLevelNavItem(
                labelRes = R.string.nav_settings,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                route = SettingsRoute,
                testTag = "nav_settings"
            )
        )
    }

    val isFullPlayerVisible = currentDestination?.hasRoute<PlayerRoute>() == true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun playTrackWithPermission(track: TrackWithFavorite) {
        ensureNotificationPermissionIfNeeded()
        viewModel.playTrack(track)
    }

    fun downloadTrackWithPermission(track: TrackWithFavorite) {
        ensureNotificationPermissionIfNeeded()
        viewModel.handleDownloadAction(track)
    }

    if (showSleepTimerSheet) {
        SleepTimerBottomSheet(
            remainingSeconds = uiState.player.sleepTimerRemainingSeconds,
            onSelectMinutes = viewModel::startSleepTimer,
            onCancelTimer = viewModel::cancelSleepTimer,
            onDismiss = { showSleepTimerSheet = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isFullPlayerVisible && !useRail) {
                    Column(
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        MiniPlayerBar(
                            playerState = uiState.player,
                            onBarClick = { navController.navigate(PlayerRoute) },
                            onPlayPauseClick = {
                                ensureNotificationPermissionIfNeeded()
                                viewModel.togglePlayPause()
                            },
                            onTimerClick = { showSleepTimerSheet = true }
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = when (item.route) {
                                    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                    is FavoritesRoute -> currentDestination?.hasRoute<FavoritesRoute>() == true
                                    is DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isFullPlayerVisible && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = when (item.route) {
                                is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                is FavoritesRoute -> currentDestination?.hasRoute<FavoritesRoute>() == true
                                is DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    uiState = uiState,
                                    onCategoryClick = { categoryId ->
                                        viewModel.selectCategoryFilter(categoryId)
                                        navigateTopLevel(LibraryRoute(categoryId))
                                    },
                                    onBrowseLibraryClick = {
                                        viewModel.selectCategoryFilter(null)
                                        navigateTopLevel(LibraryRoute())
                                    },
                                    onOpenSearchClick = {
                                        viewModel.selectCategoryFilter(null)
                                        navigateTopLevel(LibraryRoute())
                                    },
                                    onOpenSettingsClick = {
                                        navigateTopLevel(SettingsRoute)
                                    },
                                    onOpenDownloadsClick = {
                                        navigateTopLevel(DownloadsRoute)
                                    },
                                    onOpenSleepTimerClick = { showSleepTimerSheet = true },
                                    onPlayTrackClick = ::playTrackWithPermission,
                                    onDownloadTrackClick = ::downloadTrackWithPermission,
                                    onFavoriteTrackClick = viewModel::toggleFavorite
                                )
                            }

                            composable<LibraryRoute> {
                                LibraryScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategoryFilter,
                                    onToggleDownloadedOnly = viewModel::toggleDownloadedOnlyFilter,
                                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnlyFilter,
                                    onClearFilters = viewModel::clearFilters,
                                    onPlayTrackClick = ::playTrackWithPermission,
                                    onDownloadTrackClick = ::downloadTrackWithPermission,
                                    onFavoriteTrackClick = viewModel::toggleFavorite
                                )
                            }

                            composable<FavoritesRoute> {
                                FavoritesScreen(
                                    uiState = uiState,
                                    onBrowseLibraryClick = { navigateTopLevel(LibraryRoute()) },
                                    onPlayTrackClick = ::playTrackWithPermission,
                                    onDownloadTrackClick = ::downloadTrackWithPermission,
                                    onFavoriteTrackClick = viewModel::toggleFavorite
                                )
                            }

                            composable<DownloadsRoute> {
                                DownloadsScreen(
                                    uiState = uiState,
                                    onBrowseLibraryClick = { navigateTopLevel(LibraryRoute()) },
                                    onPlayTrackClick = ::playTrackWithPermission,
                                    onDownloadTrackClick = ::downloadTrackWithPermission,
                                    onCancelDownloadClick = viewModel::cancelDownload,
                                    onClearAllDownloadsClick = viewModel::clearAllDownloads,
                                    onFavoriteTrackClick = viewModel::toggleFavorite
                                )
                            }

                            composable<SettingsRoute> {
                                SettingsScreen(
                                    uiState = uiState,
                                    onBackClick = { navController.popBackStack() },
                                    onThemeModeSelected = viewModel::setThemeMode,
                                    onQualitySelected = viewModel::setStreamingQuality,
                                    onDefaultTimerSelected = viewModel::setDefaultSleepTimer,
                                    onDefaultVolumeChanged = viewModel::setDefaultVolume,
                                    onWifiOnlyChanged = viewModel::setDownloadOverWifiOnly
                                )
                            }

                            composable<PlayerRoute> {
                                PlayerScreen(
                                    playerState = uiState.player,
                                    onBackClick = { navController.popBackStack() },
                                    onPlayPauseClick = {
                                        ensureNotificationPermissionIfNeeded()
                                        viewModel.togglePlayPause()
                                    },
                                    onNextClick = viewModel::skipNext,
                                    onPreviousClick = viewModel::skipPrevious,
                                    onSeekSeconds = viewModel::seekToSeconds,
                                    onToggleRepeat = viewModel::cycleRepeatMode,
                                    onToggleShuffle = viewModel::toggleShuffle,
                                    onSpeedSelected = viewModel::setPlaybackSpeed,
                                    onVolumeChanged = viewModel::setPlayerVolume,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenSleepTimer = { showSleepTimerSheet = true }
                                )
                            }
                        }
                    }

                    if (!isFullPlayerVisible && useRail) {
                        MiniPlayerBar(
                            playerState = uiState.player,
                            onBarClick = { navController.navigate(PlayerRoute) },
                            onPlayPauseClick = {
                                ensureNotificationPermissionIfNeeded()
                                viewModel.togglePlayPause()
                            },
                            onTimerClick = { showSleepTimerSheet = true }
                        )
                    }
                }
            }
        }
    }
}
