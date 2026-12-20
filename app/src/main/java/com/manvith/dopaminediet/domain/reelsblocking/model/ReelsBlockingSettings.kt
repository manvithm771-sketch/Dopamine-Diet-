package com.manvith.dopaminediet.domain.reelsblocking.model

import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform

data class ReelsBlockingSettings(
    val isEnabled: Boolean = false,
    val protectedPlatforms: Set<ReelPlatform> = emptySet()
)
