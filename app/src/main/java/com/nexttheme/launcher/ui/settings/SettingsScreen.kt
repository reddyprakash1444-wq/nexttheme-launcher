package com.nexttheme.launcher.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexttheme.launcher.domain.model.ClockStyleOption
import com.nexttheme.launcher.domain.model.IconShapeOption
import com.nexttheme.launcher.domain.model.IconSizeOption
import com.nexttheme.launcher.domain.model.LauncherPreferences
import com.nexttheme.launcher.domain.model.ThemeMode
import com.nexttheme.launcher.domain.model.WallpaperPreset
import com.nexttheme.launcher.ui.theme.ProceduralWallpaperCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    onBack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onWallpaperPresetChange: (WallpaperPreset) -> Unit,
    onCustomWallpaperPicked: (Uri) -> Unit,
    onIconSizeChange: (IconSizeOption) -> Unit,
    onIconShapeChange: (IconShapeOption) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onHomeColumnsChange: (Int) -> Unit,
    onDrawerColumnsChange: (Int) -> Unit,
    onClockStyleChange: (ClockStyleOption) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onResetShortcuts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCustomWallpaperPicked(uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Launcher Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Default Home Launcher Status
            item {
                SettingsSectionCard(title = "Default Home Launcher") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                            contentDescription = null,
                            tint = if (isDefaultLauncher) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDefaultLauncher) {
                                    "NextTheme is your default launcher"
                                } else {
                                    "Not set as default Home app"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = if (isDefaultLauncher) {
                                    "Pressing the system Home button opens NextTheme."
                                } else {
                                    "Set NextTheme as default to replace your stock home screen."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!isDefaultLauncher) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRequestDefaultLauncher,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Set as Default Launcher")
                        }
                    }
                }
            }

            // Theme Mode
            item {
                SettingsSectionCard(title = "Theme") {
                    Text(
                        text = "Choose how NextTheme styles menus, app drawer, and settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = preferences.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ThemeMode.entries.size
                                )
                            ) {
                                Text(mode.displayName)
                            }
                        }
                    }
                }
            }

            // Wallpaper Selection
            item {
                SettingsSectionCard(title = "Wallpaper") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(WallpaperPreset.entries) { preset ->
                            val isSelected = preferences.wallpaperPreset == preset
                            WallpaperPreviewCard(
                                preset = preset,
                                isSelected = isSelected,
                                onClick = {
                                    if (preset == WallpaperPreset.CUSTOM_PHOTO) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    } else {
                                        onWallpaperPresetChange(preset)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Clock & Date
            item {
                SettingsSectionCard(title = "Clock & Date") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ClockStyleOption.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = preferences.clockStyle == style,
                                onClick = { onClockStyleChange(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ClockStyleOption.entries.size
                                )
                            ) {
                                Text(style.label)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsToggleRow(
                        title = "24-hour clock",
                        subtitle = "Display time in 24-hour format",
                        checked = preferences.use24HourClock,
                        onCheckedChange = onUse24HourChange
                    )
                }
            }

            // Icon Customization
            item {
                SettingsSectionCard(title = "Icons & Labels") {
                    Text(
                        text = "Icon Size",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        IconSizeOption.entries.forEachIndexed { index, sizeOption ->
                            SegmentedButton(
                                selected = preferences.iconSize == sizeOption,
                                onClick = { onIconSizeChange(sizeOption) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = IconSizeOption.entries.size
                                )
                            ) {
                                Text(sizeOption.label)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Icon Shape",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        IconShapeOption.entries.forEachIndexed { index, shapeOption ->
                            SegmentedButton(
                                selected = preferences.iconShape == shapeOption,
                                onClick = { onIconShapeChange(shapeOption) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = IconShapeOption.entries.size
                                )
                            ) {
                                Text(shapeOption.label)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsToggleRow(
                        title = "Show app labels",
                        subtitle = "Display app titles under icons",
                        checked = preferences.showIconLabels,
                        onCheckedChange = onShowLabelsChange
                    )
                }
            }

            // Grid Layout Customization
            item {
                SettingsSectionCard(title = "Grid Layout") {
                    ColumnOptionRow(
                        title = "Home Screen Columns",
                        selectedColumns = preferences.homeGridColumns,
                        onSelect = onHomeColumnsChange
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ColumnOptionRow(
                        title = "App Drawer Columns",
                        selectedColumns = preferences.drawerGridColumns,
                        onSelect = onDrawerColumnsChange
                    )
                }
            }

            // Shortcuts Reset & Version Footer
            item {
                SettingsSectionCard(title = "Shortcuts & Reset") {
                    OutlinedButton(
                        onClick = onResetShortcuts,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restore Default Home & Dock Apps")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "NextTheme Launcher 1.0 • Targets Android 16 (API 36) • Supports Android 8.0+",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColumnOptionRow(
    title: String,
    selectedColumns: Int,
    onSelect: (Int) -> Unit
) {
    val options = listOf(4, 5)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
        SingleChoiceSegmentedButtonRow {
            options.forEachIndexed { index, count ->
                SegmentedButton(
                    selected = selectedColumns == count,
                    onClick = { onSelect(count) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                ) {
                    Text("$count cols")
                }
            }
        }
    }
}

@Composable
private fun WallpaperPreviewCard(
    preset: WallpaperPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Column(
        modifier = Modifier
            .width(106.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            when (preset) {
                WallpaperPreset.SYSTEM_WALLPAPER -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                WallpaperPreset.CUSTOM_PHOTO -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                else -> {
                    ProceduralWallpaperCanvas(
                        preset = preset,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = preset.title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
