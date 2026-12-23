package com.manvith.dopaminediet.platform.shortformblocking

import com.manvith.dopaminediet.domain.shortformblocking.reels.usecase.GetReelsBlockingSettingsUseCase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates whether Reels blocking is enabled for a supported app package.
 * The accessibility service performs the actual blocking action.
 */
@Singleton
class ReelsBlocker @Inject constructor(
    private val getSettings: GetReelsBlockingSettingsUseCase
) {
    suspend fun shouldBlock(packageName: String): Boolean {
        val settings = getSettings()
        return settings.isEnabled &&
            settings.protectedPlatforms.any { it.packageName == packageName }
    }
}
