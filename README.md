# NextTheme Launcher

A native Android HOME launcher written in **Kotlin** and **Jetpack Compose** targeting **Android 16 (API 36)** with backward compatibility down to **Android 8.0 (API 26)**.

## Architecture

- `LauncherActivity.kt` — Native `HOME` activity (`ACTION_MAIN` + `CATEGORY_HOME` + `CATEGORY_DEFAULT`), edge-to-edge system bars, `RoleManager.ROLE_HOME` default launcher prompt, and Home button (`onNewIntent`) handling.
- `NextThemeApplication.kt` — Application class & lightweight `AppContainer`.
- `domain/model/` — Clean immutable models (`InstalledApp`, `LauncherPreferences`, `ThemeMode`, `WallpaperPreset`, `IconSizeOption`, `IconShapeOption`, `ClockStyleOption`).
- `data/discovery/` — `AppDiscoveryRepository` & `AndroidAppDiscoveryRepository` using `PackageManager` + `LauncherApps` with live package change callbacks and an `LruCache` for app icons.
- `data/preferences/` — `LauncherPreferencesRepository` backed by Jetpack DataStore Preferences.
- `ui/home/HomeScreen.kt` — Live digital clock & date, search area, customizable pinned shortcuts grid, swipe-up drawer gesture, and customizable bottom dock.
- `ui/drawer/AppDrawerScreen.kt` — Discovers all installed launchable apps with real-time search, All / Downloaded / System filters, and long-press app actions.
- `ui/settings/SettingsScreen.kt` — Default launcher setup, Light / Dark / System themes, procedural + System + custom gallery photo wallpapers, icon size/shape, clock styles, and grid columns.

## Build & Run in Android Studio

1. Open the `NextThemeLauncher/` directory in **Android Studio** (Meerkat / Narwhal or newer with Android 16 SDK API 36 installed).
2. Let Gradle sync (or run `gradle wrapper` once if `gradle-wrapper.jar` is not yet generated).
3. Click **Run** on an Android 8.0+ emulator or physical device.
4. Tap **Set** on the top banner (or go to **Settings -> Default Home Launcher**) to set **NextTheme Launcher** as your system Home app.
