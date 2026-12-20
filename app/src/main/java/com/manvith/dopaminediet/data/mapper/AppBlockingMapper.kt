package com.manvith.dopaminediet.data.mapper

import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.platform.appblocking.PlatformInstalledApp

/**
 * Converts the platform representation of an installed launchable app
 * into the platform-independent domain model.
 */
fun PlatformInstalledApp.toDomain(): InstalledApp = InstalledApp(
    packageName = packageName,
    appName = appName
)
