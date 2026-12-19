package com.manvith.screentime.domain.usage.model

data class AppUsage(
    val packageName: String,
    val appName: String,
    val foregroundTimeMillis: Long
)
