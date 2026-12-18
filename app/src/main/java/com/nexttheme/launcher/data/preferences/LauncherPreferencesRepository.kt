package com.nexttheme.launcher.data.preferences

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nexttheme.launcher.domain.model.ClockStyleOption
import com.nexttheme.launcher.domain.model.IconShapeOption
import com.nexttheme.launcher.domain.model.IconSizeOption
import com.nexttheme.launcher.domain.model.InstalledApp
import com.nexttheme.launcher.domain.model.LauncherPreferences
import com.nexttheme.launcher.domain.model.ThemeMode
import com.nexttheme.launcher.domain.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nexttheme_preferences"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val SHOW_ICON_LABELS = booleanPreferencesKey("show_icon_labels")
        val HOME_GRID_COLUMNS = intPreferencesKey("home_grid_columns")
        val DRAWER_GRID_COLUMNS = intPreferencesKey("drawer_grid_columns")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val PINNED_HOME_KEYS = stringPreferencesKey("pinned_home_keys")
        val DOCK_KEYS = stringPreferencesKey("dock_keys")
        val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        LauncherPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM,
            wallpaperPreset = WallpaperPreset.fromId(prefs[Keys.WALLPAPER_PRESET]),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH],
            iconSize = IconSizeOption.fromName(prefs[Keys.ICON_SIZE]),
            iconShape = IconShapeOption.fromName(prefs[Keys.ICON_SHAPE]),
            showIconLabels = prefs[Keys.SHOW_ICON_LABELS] ?: true,
            homeGridColumns = (prefs[Keys.HOME_GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            drawerGridColumns = (prefs[Keys.DRAWER_GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            clockStyle = ClockStyleOption.fromName(prefs[Keys.CLOCK_STYLE]),
            pinnedHomeKeys = decodeList(prefs[Keys.PINNED_HOME_KEYS]),
            dockKeys = decodeList(prefs[Keys.DOCK_KEYS]),
            hasInitializedDefaults = prefs[Keys.INITIALIZED_DEFAULTS] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.launcherDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.launcherDataStore.edit { it[Keys.WALLPAPER_PRESET] = preset.id }
    }

    suspend fun saveCustomWallpaperFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, "custom_wallpaper.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            context.launcherDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_WALLPAPER_PATH] = destFile.absolutePath
                prefs[Keys.WALLPAPER_PRESET] = WallpaperPreset.CUSTOM_PHOTO.id
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun setIconSize(size: IconSizeOption) {
        context.launcherDataStore.edit { it[Keys.ICON_SIZE] = size.name }
    }

    suspend fun setIconShape(shape: IconShapeOption) {
        context.launcherDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setShowIconLabels(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_ICON_LABELS] = show }
    }

    suspend fun setHomeGridColumns(columns: Int) {
        context.launcherDataStore.edit { it[Keys.HOME_GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setDrawerGridColumns(columns: Int) {
        context.launcherDataStore.edit { it[Keys.DRAWER_GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24Hour }
    }

    suspend fun setClockStyle(style: ClockStyleOption) {
        context.launcherDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun pinToHome(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_HOME_KEYS]).toMutableList()
            if (!current.contains(componentKey) && current.size < 16) {
                current.add(componentKey)
                prefs[Keys.PINNED_HOME_KEYS] = encodeList(current)
            }
        }
    }

    suspend fun removeFromHome(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val updated = decodeList(prefs[Keys.PINNED_HOME_KEYS]).filterNot { it == componentKey }
            prefs[Keys.PINNED_HOME_KEYS] = encodeList(updated)
        }
    }

    suspend fun pinToDock(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.DOCK_KEYS]).toMutableList()
            if (!current.contains(componentKey)) {
                if (current.size >= 5) {
                    current.removeAt(current.lastIndex)
                }
                current.add(componentKey)
                prefs[Keys.DOCK_KEYS] = encodeList(current)
            }
        }
    }

    suspend fun removeFromDock(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val updated = decodeList(prefs[Keys.DOCK_KEYS]).filterNot { it == componentKey }
            prefs[Keys.DOCK_KEYS] = encodeList(updated)
        }
    }

    suspend fun initializeDefaultShortcutsIfNeeded(installedApps: List<InstalledApp>) {
        if (installedApps.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            if (prefs[Keys.INITIALIZED_DEFAULTS] == true) return@edit
            val (dock, home) = computeSmartDefaults(installedApps)
            prefs[Keys.DOCK_KEYS] = encodeList(dock)
            prefs[Keys.PINNED_HOME_KEYS] = encodeList(home)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    suspend fun resetShortcutsToDefaults(installedApps: List<InstalledApp>) {
        if (installedApps.isEmpty()) return
        val (dock, home) = computeSmartDefaults(installedApps)
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DOCK_KEYS] = encodeList(dock)
            prefs[Keys.PINNED_HOME_KEYS] = encodeList(home)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    private fun computeSmartDefaults(installedApps: List<InstalledApp>): Pair<List<String>, List<String>> {
        val dockPriorityKeywords = listOf(
            listOf("dialer", "phone", "contacts"),
            listOf("messaging", "mms", "messages"),
            listOf("chrome", "browser", "firefox"),
            listOf("camera")
        )

        val dock = mutableListOf<String>()
        for (group in dockPriorityKeywords) {
            val match = installedApps.firstOrNull { app ->
                !dock.contains(app.componentKey) && group.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                }
            }
            if (match != null) {
                dock.add(match.componentKey)
            }
        }

        if (dock.size < 4) {
            for (app in installedApps) {
                if (dock.size >= 4) break
                if (!dock.contains(app.componentKey)) {
                    dock.add(app.componentKey)
                }
            }
        }

        val homePriorityKeywords = listOf(
            "photos", "gallery", "vending", "play store", "settings",
            "clock", "deskclock", "calendar", "maps", "gmail", "calculator"
        )
        val home = mutableListOf<String>()
        for (kw in homePriorityKeywords) {
            if (home.size >= 8) break
            val match = installedApps.firstOrNull { app ->
                !dock.contains(app.componentKey) &&
                    !home.contains(app.componentKey) &&
                    (app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true))
            }
            if (match != null) {
                home.add(match.componentKey)
            }
        }

        if (home.size < 8) {
            for (app in installedApps) {
                if (home.size >= 8) break
                if (!dock.contains(app.componentKey) && !home.contains(app.componentKey)) {
                    home.add(app.componentKey)
                }
            }
        }

        return dock to home
    }

    private fun encodeList(items: List<String>): String =
        items.filter { it.isNotBlank() }.joinToString(separator = "\n")

    private fun decodeList(raw: String?): List<String> =
        raw?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
}
