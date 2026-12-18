package com.nexttheme.launcher.data.discovery

import android.app.SearchManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.UserHandle
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.nexttheme.launcher.domain.model.InstalledApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AndroidAppDiscoveryRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AppDiscoveryRepository {

    private val packageManager: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    override val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val iconCache = LruCache<String, ImageBitmap>(200)

    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
            evictPackageIcons(packageName)
            scope.launch { refreshApps() }
        }

        override fun onPackageAdded(packageName: String?, user: UserHandle?) {
            scope.launch { refreshApps() }
        }

        override fun onPackageChanged(packageName: String?, user: UserHandle?) {
            evictPackageIcons(packageName)
            scope.launch { refreshApps() }
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean
        ) {
            packageNames?.forEach(::evictPackageIcons)
            scope.launch { refreshApps() }
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?,
            user: UserHandle?,
            replacing: Boolean
        ) {
            packageNames?.forEach(::evictPackageIcons)
            scope.launch { refreshApps() }
        }
    }

    init {
        try {
            launcherApps?.registerCallback(launcherAppsCallback)
        } catch (_: SecurityException) {
            // Fallback gracefully if callback registration is restricted
        }
        scope.launch { refreshApps() }
    }

    override suspend fun refreshApps() = withContext(ioDispatcher) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolvedActivities: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        }

        val seenComponents = HashSet<String>(resolvedActivities.size)
        val discovered = ArrayList<InstalledApp>(resolvedActivities.size)

        for (resolveInfo in resolvedActivities) {
            val activityInfo = resolveInfo.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            val cls = activityInfo.name ?: continue

            // Avoid showing NextTheme Launcher inside its own app drawer
            if (pkg == context.packageName) continue

            val key = "$pkg/$cls"
            if (!seenComponents.add(key)) continue

            val appInfo = activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = resolveInfo.loadLabel(packageManager)?.toString()?.trim()
                ?.takeIf { it.isNotEmpty() } ?: pkg

            discovered.add(
                InstalledApp(
                    packageName = pkg,
                    activityName = cls,
                    label = label,
                    isSystemApp = isSystem
                )
            )
        }

        discovered.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
        _installedApps.value = discovered
    }

    override suspend fun loadAppIcon(componentKey: String, iconSizePx: Int): ImageBitmap? {
        iconCache.get(componentKey)?.let { return it }

        return withContext(ioDispatcher) {
            iconCache.get(componentKey)?.let { return@withContext it }

            val parts = componentKey.split("/", limit = 2)
            if (parts.size != 2) return@withContext null
            val componentName = ComponentName(parts[0], parts[1])

            val drawable: Drawable? = try {
                packageManager.getActivityIcon(componentName)
            } catch (_: PackageManager.NameNotFoundException) {
                try {
                    packageManager.getApplicationIcon(parts[0])
                } catch (_: PackageManager.NameNotFoundException) {
                    null
                }
            }

            val bitmap = drawable?.let { drawableToBitmap(it, iconSizePx.coerceIn(72, 256)) }
            val imageBitmap = bitmap?.asImageBitmap()
            if (imageBitmap != null) {
                iconCache.put(componentKey, imageBitmap)
            }
            imageBitmap
        }
    }

    override fun launchApp(app: InstalledApp): Boolean {
        val component = ComponentName(app.packageName, app.activityName)
        val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            this.component = component
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }

        return try {
            context.startActivity(explicitIntent)
            true
        } catch (_: ActivityNotFoundException) {
            val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (fallback != null) {
                try {
                    context.startActivity(fallback)
                    true
                } catch (_: Exception) {
                    false
                }
            } else {
                false
            }
        } catch (_: SecurityException) {
            false
        }
    }

    override fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No-op if settings activity is unavailable
        }
    }

    override fun requestUninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No-op if package installer is unavailable
        }
    }

    override fun openDeviceSearch(): Boolean {
        val searchIntent = Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(searchIntent)
            true
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }
    }

    override fun isDefaultLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    private fun evictPackageIcons(packageName: String?) {
        if (packageName == null) return
        val snapshot = iconCache.snapshot()
        for (key in snapshot.keys) {
            if (key.startsWith("$packageName/")) {
                iconCache.remove(key)
            }
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= targetSize * 2 && src.height <= targetSize * 2) {
                return src
            }
            return Bitmap.createScaledBitmap(src, targetSize, targetSize, true)
        }

        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: targetSize
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: targetSize
        val scaledWidth = width.coerceAtMost(targetSize * 2)
        val scaledHeight = height.coerceAtMost(targetSize * 2)

        val bitmap = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
