package com.manvith.dopaminediet.domain.usage.model

data class UsageSummary(
    val totalForegroundTimeMillis: Long,
    val apps: List<AppUsage>
)
