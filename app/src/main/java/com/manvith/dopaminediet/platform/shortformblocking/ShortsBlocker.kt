package com.manvith.dopaminediet.platform.shortformblocking

import com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase.GetShortsBlockingSettingsUseCase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates whether YouTube Shorts blocking is enabled.
 * The accessibility service performs the actual blocking action.
 */
@Singleton
class ShortsBlocker @Inject constructor(
    private val getSettings: GetShortsBlockingSettingsUseCase
) {
    suspend fun shouldBlock(packageName: String): Boolean {
        if (packageName != YOUTUBE_PACKAGE) return false
        return getSettings().isEnabled
    }

    private companion object {
        const val YOUTUBE_PACKAGE = "com.google.android.youtube"
    }
}
