package com.manvith.dopaminediet.domain.screentime.model

data class ScreenTimeSummary(
    val dateStartMillis: Long,
    val totalForegroundTimeMillis: Long,
    val apps: List<AppUsage>
)
