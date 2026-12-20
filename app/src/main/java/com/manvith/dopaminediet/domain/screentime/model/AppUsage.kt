package com.manvith.dopaminediet.domain.screentime.model

data class AppUsage(
    val packageName: String,
    val appName: String,
    val foregroundTimeMillis: Long
)
