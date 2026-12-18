package com.nexttheme.launcher

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexttheme.launcher.ui.LauncherDestination
import com.nexttheme.launcher.ui.LauncherViewModel
import com.nexttheme.launcher.ui.components.AppContextSheet
import com.nexttheme.launcher.ui.drawer.AppDrawerScreen
import com.nexttheme.launcher.ui.home.HomeScreen
import com.nexttheme.launcher.ui.settings.SettingsScreen
import com.nexttheme.launcher.ui.theme.NextThemeLauncherTheme
import com.nexttheme.launcher.ui.theme.WallpaperBackground

class LauncherActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.factory((application as NextThemeApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val roleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshLauncherStatus()
            }

            val requestDefaultHome: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roleManager = getSystemService(RoleManager::class.java)
                    if (roleManager != null &&
                        roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                        !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                    ) {
                        roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                    } else {
                        startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                    }
                } else {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            }

            // Sync system bar icon contrast with current screen & wallpaper
            LaunchedEffect(uiState.destination, uiState.preferences.wallpaperPreset, uiState.preferences.themeMode) {
                val useDarkIcons = when (uiState.destination) {
                    LauncherDestination.HOME -> !uiState.preferences.wallpaperPreset.prefersLightContent
                    LauncherDestination.DRAWER,
                    LauncherDestination.SETTINGS -> false
                }
                if (useDarkIcons) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            Color.Transparent.toArgb(),
                            Color.Transparent.toArgb()
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            Color.Transparent.toArgb(),
                            Color.Transparent.toArgb()
                        )
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
                        navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
                    )
                }
            }

            // Pressing Back returns from Drawer/Settings to Home; on Home it stays put like a real launcher
            BackHandler(enabled = true) {
                if (uiState.contextMenuApp != null) {
                    viewModel.dismissAppContextMenu()
                } else if (uiState.destination != LauncherDestination.HOME) {
                    viewModel.navigateHome()
                }
            }

            NextThemeLauncherTheme(themeMode = uiState.preferences.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    WallpaperBackground(
                        preset = uiState.preferences.wallpaperPreset,
                        customWallpaperPath = uiState.preferences.customWallpaperPath
                    )

                    AnimatedContent(
                        targetState = uiState.destination,
                        transitionSpec = {
                            when (targetState) {
                                LauncherDestination.DRAWER -> {
                                    (slideInVertically { it / 3 } + fadeIn()) togetherWith fadeOut()
                                }
                                LauncherDestination.SETTINGS -> {
                                    fadeIn() togetherWith fadeOut()
                                }
                                LauncherDestination.HOME -> {
                                    fadeIn() togetherWith (slideOutVertically { it / 4 } + fadeOut())
                                }
                            }
                        },
                        label = "launcher_navigation"
                    ) { destination ->
                        when (destination) {
                            LauncherDestination.HOME -> {
                                HomeScreen(
                                    preferences = uiState.preferences,
                                    pinnedApps = uiState.pinnedHomeApps,
                                    dockApps = uiState.dockApps,
                                    allApps = uiState.allApps,
                                    isDefaultLauncher = uiState.isDefaultLauncher,
                                    showDefaultPrompt = uiState.showDefaultPrompt,
                                    onDismissDefaultPrompt = viewModel::dismissDefaultPrompt,
                                    onRequestDefaultLauncher = requestDefaultHome,
                                    onLoadIcon = viewModel::loadAppIcon,
                                    onLaunchApp = viewModel::launchApp,
                                    onLongPressApp = viewModel::openAppContextMenu,
                                    onPinAppToHome = viewModel::pinToHome,
                                    onOpenDrawer = viewModel::openDrawer,
                                    onOpenDeviceSearch = viewModel::openDeviceSearch,
                                    onOpenSettings = viewModel::openSettings
                                )
                            }

                            LauncherDestination.DRAWER -> {
                                AppDrawerScreen(
                                    apps = uiState.allApps,
                                    preferences = uiState.preferences,
                                    searchQuery = uiState.drawerSearchQuery,
                                    focusSearchOnOpen = uiState.focusDrawerSearch,
                                    onSearchQueryChange = viewModel::onDrawerSearchChange,
                                    onLoadIcon = viewModel::loadAppIcon,
                                    onLaunchApp = viewModel::launchApp,
                                    onLongPressApp = viewModel::openAppContextMenu,
                                    onOpenSettings = viewModel::openSettings,
                                    onClose = viewModel::navigateHome
                                )
                            }

                            LauncherDestination.SETTINGS -> {
                                SettingsScreen(
                                    preferences = uiState.preferences,
                                    isDefaultLauncher = uiState.isDefaultLauncher,
                                    onBack = viewModel::navigateHome,
                                    onRequestDefaultLauncher = requestDefaultHome,
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onWallpaperPresetChange = viewModel::setWallpaperPreset,
                                    onCustomWallpaperPicked = viewModel::saveCustomWallpaper,
                                    onIconSizeChange = viewModel::setIconSize,
                                    onIconShapeChange = viewModel::setIconShape,
                                    onShowLabelsChange = viewModel::setShowIconLabels,
                                    onHomeColumnsChange = viewModel::setHomeGridColumns,
                                    onDrawerColumnsChange = viewModel::setDrawerGridColumns,
                                    onClockStyleChange = viewModel::setClockStyle,
                                    onUse24HourChange = viewModel::setUse24HourClock,
                                    onResetShortcuts = viewModel::resetShortcuts
                                )
                            }
                        }
                    }

                    uiState.contextMenuApp?.let { selectedApp ->
                        AppContextSheet(
                            app = selectedApp,
                            isPinnedToHome = uiState.preferences.pinnedHomeKeys.contains(selectedApp.componentKey),
                            isPinnedToDock = uiState.preferences.dockKeys.contains(selectedApp.componentKey),
                            onLoadIcon = viewModel::loadAppIcon,
                            onDismiss = viewModel::dismissAppContextMenu,
                            onOpenApp = { viewModel.launchApp(selectedApp) },
                            onToggleHomePin = { viewModel.toggleHomePin(selectedApp) },
                            onToggleDockPin = { viewModel.toggleDockPin(selectedApp) },
                            onAppInfo = { viewModel.openAppInfo(selectedApp) },
                            onUninstall = { viewModel.requestUninstall(selectedApp) }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshLauncherStatus()
        viewModel.refreshInstalledApps()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_HOME)
        ) {
            viewModel.navigateHome()
        }
    }
}
