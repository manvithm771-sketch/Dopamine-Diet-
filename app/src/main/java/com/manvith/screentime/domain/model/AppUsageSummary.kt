package com.manvith.screentime.domain.model
data class AppUsageSummary(val packageName: String, val totalForegroundMillis: Long, val lastUsedEpochMillis: Long?)
