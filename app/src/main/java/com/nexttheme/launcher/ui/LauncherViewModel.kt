package com.nexttheme.launcher.ui

import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nexttheme.launcher.AppContainer
import com.nexttheme.launcher.data.discovery.AppDiscoveryRepository
import com.nexttheme.launcher.data.preferences.LauncherPreferencesRepository
import com.nexttheme.launcher.domain.model.ClockStyleOption
import com.nexttheme.launcher.domain.model.IconShapeOption
import com.nexttheme.launcher.domain.model.IconSizeOption
import com.nexttheme.launcher.domain.model.InstalledApp
import com.nexttheme.launcher.domain.model.LauncherPreferences
import com.nexttheme.launcher.domain.model.ThemeMode
import com.nexttheme.launcher.domain.model.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LauncherDestination {
    HOME,
    DRAWER,
    SETTINGS
}

data class LauncherUiState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val allApps: List<InstalledApp> = emptyList(),
    val pinnedHomeApps: List<InstalledApp> = emptyList(),
    val dockApps: List<InstalledApp> = emptyList(),
    val drawerSearchQuery: String = "",
    val focusDrawerSearch: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val showDefaultPrompt: Boolean = true,
    val contextMenuApp: InstalledApp? = null
)

private data class TransientUiState(
    val destination: LauncherDestination = LauncherDestination.HOME,
    val drawerSearchQuery: String = "",
    val focusDrawerSearch: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val showDefaultPrompt: Boolean = true,
    val contextMenuApp: InstalledApp? = null
)

class LauncherViewModel(
    private val appDiscoveryRepository: AppDiscoveryRepository,
    private val preferencesRepository: LauncherPreferencesRepository
) : ViewModel() {

    private val transientState = MutableStateFlow(
        TransientUiState(isDefaultLauncher = appDiscoveryRepository.isDefaultLauncher())
    )

    val uiState: StateFlow<LauncherUiState> = combine(
        appDiscoveryRepository.installedApps,
        preferencesRepository.preferencesFlow,
        transientState
    ) { apps, prefs, ui ->
        val appMap = apps.associateBy { it.componentKey }
        val pinnedHome = prefs.pinnedHomeKeys.mapNotNull { appMap[it] }
        val dock = prefs.dockKeys.mapNotNull { appMap[it] }

        LauncherUiState(
            destination = ui.destination,
            preferences = prefs,
            allApps = apps,
            pinnedHomeApps = pinnedHome,
            dockApps = dock,
            drawerSearchQuery = ui.drawerSearchQuery,
            focusDrawerSearch = ui.focusDrawerSearch,
            isDefaultLauncher = ui.isDefaultLauncher,
            showDefaultPrompt = ui.showDefaultPrompt,
            contextMenuApp = ui.contextMenuApp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            isDefaultLauncher = appDiscoveryRepository.isDefaultLauncher()
        )
    )

    init {
        viewModelScope.launch {
            appDiscoveryRepository.installedApps.collect { apps ->
                if (apps.isNotEmpty()) {
                    preferencesRepository.initializeDefaultShortcutsIfNeeded(apps)
                }
            }
        }
    }

    fun refreshLauncherStatus() {
        val isDefault = appDiscoveryRepository.isDefaultLauncher()
        transientState.update { it.copy(isDefaultLauncher = isDefault) }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            appDiscoveryRepository.refreshApps()
        }
    }

    fun navigateHome() {
        transientState.update {
            it.copy(
                destination = LauncherDestination.HOME,
                drawerSearchQuery = "",
                focusDrawerSearch = false,
                contextMenuApp = null
            )
        }
    }

    fun openDrawer(focusSearch: Boolean) {
        transientState.update {
            it.copy(
                destination = LauncherDestination.DRAWER,
                focusDrawerSearch = focusSearch
            )
        }
    }

    fun openSettings() {
        transientState.update {
            it.copy(
                destination = LauncherDestination.SETTINGS,
                focusDrawerSearch = false
            )
        }
    }

    fun onDrawerSearchChange(query: String) {
        transientState.update { it.copy(drawerSearchQuery = query) }
    }

    fun dismissDefaultPrompt() {
        transientState.update { it.copy(showDefaultPrompt = false) }
    }

    fun openAppContextMenu(app: InstalledApp) {
        transientState.update { it.copy(contextMenuApp = app) }
    }

    fun dismissAppContextMenu() {
        transientState.update { it.copy(contextMenuApp = null) }
    }

    suspend fun loadAppIcon(componentKey: String, iconSizePx: Int): ImageBitmap? =
        appDiscoveryRepository.loadAppIcon(componentKey, iconSizePx)

    fun launchApp(app: InstalledApp) {
        appDiscoveryRepository.launchApp(app)
    }

    fun openAppInfo(app: InstalledApp) {
        appDiscoveryRepository.openAppInfo(app.packageName)
    }

    fun requestUninstall(app: InstalledApp) {
        appDiscoveryRepository.requestUninstall(app.packageName)
    }

    fun openDeviceSearch() {
        if (!appDiscoveryRepository.openDeviceSearch()) {
            openDrawer(focusSearch = true)
        }
    }

    fun pinToHome(app: InstalledApp) {
        viewModelScope.launch {
            preferencesRepository.pinToHome(app.componentKey)
        }
    }

    fun toggleHomePin(app: InstalledApp) {
        viewModelScope.launch {
            val isPinned = uiState.value.preferences.pinnedHomeKeys.contains(app.componentKey)
            if (isPinned) {
                preferencesRepository.removeFromHome(app.componentKey)
            } else {
                preferencesRepository.pinToHome(app.componentKey)
            }
        }
    }

    fun toggleDockPin(app: InstalledApp) {
        viewModelScope.launch {
            val isPinned = uiState.value.preferences.dockKeys.contains(app.componentKey)
            if (isPinned) {
                preferencesRepository.removeFromDock(app.componentKey)
            } else {
                preferencesRepository.pinToDock(app.componentKey)
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch { preferencesRepository.setWallpaperPreset(preset) }
    }

    fun saveCustomWallpaper(uri: Uri) {
        viewModelScope.launch { preferencesRepository.saveCustomWallpaperFromUri(uri) }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch { preferencesRepository.setIconSize(size) }
    }

    fun setIconShape(shape: IconShapeOption) {
        viewModelScope.launch { preferencesRepository.setIconShape(shape) }
    }

    fun setShowIconLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowIconLabels(show) }
    }

    fun setHomeGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.setHomeGridColumns(columns) }
    }

    fun setDrawerGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.setDrawerGridColumns(columns) }
    }

    fun setClockStyle(style: ClockStyleOption) {
        viewModelScope.launch { preferencesRepository.setClockStyle(style) }
    }

    fun setUse24HourClock(use24Hour: Boolean) {
        viewModelScope.launch { preferencesRepository.setUse24HourClock(use24Hour) }
    }

    fun resetShortcuts() {
        viewModelScope.launch {
            preferencesRepository.resetShortcutsToDefaults(uiState.value.allApps)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LauncherViewModel(
                        appDiscoveryRepository = container.appDiscoveryRepository,
                        preferencesRepository = container.preferencesRepository
                    ) as T
                }
            }
    }
}
