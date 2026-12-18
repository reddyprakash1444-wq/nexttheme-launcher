package com.nexttheme.launcher

import android.app.Application
import com.nexttheme.launcher.data.discovery.AndroidAppDiscoveryRepository
import com.nexttheme.launcher.data.discovery.AppDiscoveryRepository
import com.nexttheme.launcher.data.preferences.LauncherPreferencesRepository

class AppContainer(application: Application) {
    val appDiscoveryRepository: AppDiscoveryRepository by lazy {
        AndroidAppDiscoveryRepository(application.applicationContext)
    }

    val preferencesRepository: LauncherPreferencesRepository by lazy {
        LauncherPreferencesRepository(application.applicationContext)
    }
}

class NextThemeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
