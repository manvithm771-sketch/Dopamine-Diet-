package com.manvith.dopaminediet.data.mapper

import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.platform.screentime.PlatformAppUsage

/**
 * Converts the Android usage-statistics representation into a domain model.
 */
fun PlatformAppUsage.toDomain(appName: String): AppUsage = AppUsage(
    packageName = packageName,
    appName = appName,
    foregroundTimeMillis = foregroundTimeMillis
)
