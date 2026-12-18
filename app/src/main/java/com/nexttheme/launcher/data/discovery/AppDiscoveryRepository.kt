package com.nexttheme.launcher.data.discovery

import androidx.compose.ui.graphics.ImageBitmap
import com.nexttheme.launcher.domain.model.InstalledApp
import kotlinx.coroutines.flow.StateFlow

interface AppDiscoveryRepository {
    val installedApps: StateFlow<List<InstalledApp>>

    suspend fun refreshApps()

    suspend fun loadAppIcon(componentKey: String, iconSizePx: Int): ImageBitmap?

    fun launchApp(app: InstalledApp): Boolean

    fun openAppInfo(packageName: String)

    fun requestUninstall(packageName: String)

    fun openDeviceSearch(): Boolean

    fun isDefaultLauncher(): Boolean
}
