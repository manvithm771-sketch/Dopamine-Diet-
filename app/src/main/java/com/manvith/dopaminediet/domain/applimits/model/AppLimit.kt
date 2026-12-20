package com.manvith.dopaminediet.domain.applimits.model

data class AppLimit(
    val packageName: String,
    val limitSeconds: Long
) {
    init {
        require(packageName.isNotBlank())
        require(limitSeconds > 0L)
    }
}
