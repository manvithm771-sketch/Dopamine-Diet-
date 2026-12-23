package com.manvith.dopaminediet.domain.shortformblocking.reels.model

import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform

data class ReelsBlockingSettings(
    val isEnabled: Boolean = false,
    val protectedPlatforms: Set<ReelPlatform> = emptySet()
)
