package com.nexttheme.launcher.domain.model

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}
