package com.manvith.dopaminediet.domain.shortformblocking.reels.usecase

import com.manvith.dopaminediet.domain.shortformblocking.reels.model.ReelsBlockingSettings
import com.manvith.dopaminediet.domain.shortformblocking.reels.repository.ReelsBlockingRepository
import javax.inject.Inject

class UpdateReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    suspend operator fun invoke(settings: ReelsBlockingSettings) {
        repository.updateSettings(settings)
    }
}
