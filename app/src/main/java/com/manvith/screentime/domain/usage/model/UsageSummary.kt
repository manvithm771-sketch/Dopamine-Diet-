package com.manvith.screentime.domain.usage.model

data class UsageSummary(
    val totalForegroundTimeMillis: Long,
    val apps: List<AppUsage>
)
