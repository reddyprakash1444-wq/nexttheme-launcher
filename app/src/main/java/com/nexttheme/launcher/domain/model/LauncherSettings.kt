package com.nexttheme.launcher.domain.model

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class WallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val prefersLightContent: Boolean
) {
    AURORA_DUSK(
        id = "aurora_dusk",
        title = "Aurora Dusk",
        subtitle = "Deep indigo & glacial cyan mesh",
        prefersLightContent = true
    ),
    OBSIDIAN_SLATE(
        id = "obsidian_slate",
        title = "Obsidian Slate",
        subtitle = "Charcoal carbon & soft graphite",
        prefersLightContent = true
    ),
    WARM_PARCHMENT(
        id = "warm_parchment",
        title = "Warm Parchment",
        subtitle = "Soft sandstone & amber glow",
        prefersLightContent = false
    ),
    MIST_DAYLIGHT(
        id = "mist_daylight",
        title = "Mist Daylight",
        subtitle = "Airy horizon & seafoam tint",
        prefersLightContent = false
    ),
    EMERALD_NOCTURNE(
        id = "emerald_nocturne",
        title = "Emerald Nocturne",
        subtitle = "Forest jade & midnight slate",
        prefersLightContent = true
    ),
    SOLAR_CORAL(
        id = "solar_coral",
        title = "Solar Coral",
        subtitle = "Dusk plum & warm coral sheen",
        prefersLightContent = true
    ),
    SYSTEM_WALLPAPER(
        id = "system_wallpaper",
        title = "System Wallpaper",
        subtitle = "Render your Android system wallpaper",
        prefersLightContent = true
    ),
    CUSTOM_PHOTO(
        id = "custom_photo",
        title = "Custom Photo",
        subtitle = "Selected from your device gallery",
        prefersLightContent = true
    );

    companion object {
        fun fromId(id: String?): WallpaperPreset =
            entries.firstOrNull { it.id == id } ?: AURORA_DUSK
    }
}

enum class IconSizeOption(val label: String, val sizeDp: Int) {
    SMALL("Compact", 46),
    MEDIUM("Balanced", 56),
    LARGE("Large", 64);

    companion object {
        fun fromName(name: String?): IconSizeOption =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class IconShapeOption(val label: String, val cornerFraction: Float) {
    SQUIRCLE("Squircle", 0.30f),
    ROUNDED("Rounded", 0.20f),
    CIRCLE("Circle", 0.50f);

    companion object {
        fun fromName(name: String?): IconShapeOption =
            entries.firstOrNull { it.name == name } ?: SQUIRCLE
    }
}

enum class ClockStyleOption(val label: String) {
    MODERN_STACKED("Stacked"),
    COMPACT_INLINE("Compact"),
    MINIMAL_LIGHT("Minimal");

    companion object {
        fun fromName(name: String?): ClockStyleOption =
            entries.firstOrNull { it.name == name } ?: MODERN_STACKED
    }
}

data class LauncherPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA_DUSK,
    val customWallpaperPath: String? = null,
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val showIconLabels: Boolean = true,
    val homeGridColumns: Int = 4,
    val drawerGridColumns: Int = 4,
    val use24HourClock: Boolean = false,
    val clockStyle: ClockStyleOption = ClockStyleOption.MODERN_STACKED,
    val pinnedHomeKeys: List<String> = emptyList(),
    val dockKeys: List<String> = emptyList(),
    val hasInitializedDefaults: Boolean = false
)
