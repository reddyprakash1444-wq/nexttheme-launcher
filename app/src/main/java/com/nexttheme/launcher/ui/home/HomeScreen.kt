package com.nexttheme.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexttheme.launcher.domain.model.InstalledApp
import com.nexttheme.launcher.domain.model.LauncherPreferences
import com.nexttheme.launcher.ui.components.AppIconItem
import com.nexttheme.launcher.ui.components.ClockDateWidget
import com.nexttheme.launcher.ui.components.HomeSearchBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    preferences: LauncherPreferences,
    pinnedApps: List<InstalledApp>,
    dockApps: List<InstalledApp>,
    allApps: List<InstalledApp>,
    isDefaultLauncher: Boolean,
    showDefaultPrompt: Boolean,
    onDismissDefaultPrompt: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onLoadIcon: suspend (String, Int) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onPinAppToHome: (InstalledApp) -> Unit,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onOpenDeviceSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lightOnWallpaper = preferences.wallpaperPreset.prefersLightContent
    val contentColor = if (lightOnWallpaper) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val glassBg = if (lightOnWallpaper) {
        Color(0xFF0F172A).copy(alpha = 0.40f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.68f)
    }
    val glassBorder = if (lightOnWallpaper) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }

    var showShortcutPicker by remember { mutableStateOf(false) }
    var cumulativeDrag by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { cumulativeDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDrag += dragAmount
                    },
                    onDragEnd = {
                        if (cumulativeDrag < -90f) {
                            onOpenDrawer(false)
                        }
                        cumulativeDrag = 0f
                    }
                )
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (!isDefaultLauncher && showDefaultPrompt) {
            DefaultLauncherBanner(
                containerColor = glassBg,
                borderColor = glassBorder,
                contentColor = contentColor,
                onSetDefault = onRequestDefaultLauncher,
                onDismiss = onDismissDefaultPrompt
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        ClockDateWidget(
            use24HourClock = preferences.use24HourClock,
            clockStyle = preferences.clockStyle,
            contentColor = contentColor,
            useTextShadow = lightOnWallpaper,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        HomeSearchBar(
            containerColor = glassBg,
            borderColor = glassBorder,
            contentColor = contentColor,
            onSearchAppsClick = { onOpenDrawer(true) },
            onDeviceSearchClick = onOpenDeviceSearch,
            onSettingsClick = onOpenSettings
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Customizable Home Screen Shortcuts Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(preferences.homeGridColumns),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = pinnedApps,
                key = { it.componentKey }
            ) { app ->
                AppIconItem(
                    app = app,
                    iconSize = preferences.iconSize,
                    iconShape = preferences.iconShape,
                    showLabel = preferences.showIconLabels,
                    labelColor = contentColor,
                    useTextShadow = lightOnWallpaper,
                    onLoadIcon = onLoadIcon,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app) }
                )
            }

            if (pinnedApps.size < 16) {
                item(key = "add_shortcut_tile") {
                    AddShortcutTile(
                        iconSizeDp = preferences.iconSize.sizeDp,
                        showLabel = preferences.showIconLabels,
                        containerColor = glassBg,
                        borderColor = glassBorder,
                        contentColor = contentColor,
                        onClick = { showShortcutPicker = true }
                    )
                }
            }
        }

        // Swipe up / App Drawer Trigger
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenDrawer(false) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Open app drawer",
                    tint = contentColor.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "All Apps",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.78f)
                )
            }
        }

        // Bottom Navigation Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(glassBg)
                .border(width = 1.dp, color = glassBorder, shape = RoundedCornerShape(28.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AppIconItem(
                        app = app,
                        iconSize = preferences.iconSize,
                        iconShape = preferences.iconShape,
                        showLabel = false,
                        labelColor = contentColor,
                        useTextShadow = lightOnWallpaper,
                        onLoadIcon = onLoadIcon,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) }
                    )
                }
            }

            // Dedicated Drawer Shortcut inside Dock when dock has fewer than 5 apps
            if (dockApps.size < 5) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(preferences.iconSize.sizeDp.dp)
                            .clip(CircleShape)
                            .background(contentColor.copy(alpha = 0.14f))
                            .clickable { onOpenDrawer(false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "App Drawer",
                            tint = contentColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }

    if (showShortcutPicker) {
        ShortcutPickerSheet(
            allApps = allApps,
            pinnedKeys = preferences.pinnedHomeKeys.toSet(),
            onLoadIcon = onLoadIcon,
            onSelectApp = { app ->
                onPinAppToHome(app)
                showShortcutPicker = false
            },
            onDismiss = { showShortcutPicker = false }
        )
    }
}

@Composable
private fun DefaultLauncherBanner(
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    onSetDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Make NextTheme your Home app",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            )
            Text(
                text = "Press Home anytime to return here",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.72f)
                )
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onSetDefault,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = "Set", style = MaterialTheme.typography.labelMedium)
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss",
                tint = contentColor.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AddShortcutTile(
    iconSizeDp: Int,
    showLabel: Boolean,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(RoundedCornerShape((iconSizeDp * 0.30f).dp))
                .background(containerColor)
                .border(1.dp, borderColor, RoundedCornerShape((iconSizeDp * 0.30f).dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add app shortcut",
                tint = contentColor.copy(alpha = 0.88f),
                modifier = Modifier.size(24.dp)
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add",
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    color = contentColor.copy(alpha = 0.85f)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortcutPickerSheet(
    allApps: List<InstalledApp>,
    pinnedKeys: Set<String>,
    onLoadIcon: suspend (String, Int) -> ImageBitmap?,
    onSelectApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf("") }
    val filteredApps = remember(allApps, pinnedKeys, filter) {
        allApps.filter { app ->
            !pinnedKeys.contains(app.componentKey) &&
                (filter.isBlank() || app.label.contains(filter, ignoreCase = true))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Pin App to Home Screen",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = { Text("Filter installed apps...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                items(filteredApps, key = { it.componentKey }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectApp(app) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconItem(
                            app = app,
                            iconSize = com.nexttheme.launcher.domain.model.IconSizeOption.SMALL,
                            iconShape = com.nexttheme.launcher.domain.model.IconShapeOption.SQUIRCLE,
                            showLabel = false,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            useTextShadow = false,
                            onLoadIcon = onLoadIcon,
                            onClick = { onSelectApp(app) },
                            onLongClick = { onSelectApp(app) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
