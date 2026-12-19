package com.manvith.dopaminediet.domain.usage.model

data class AppUsage(
    val packageName: String,
    val appName: String,
    val foregroundTimeMillis: Long
)
