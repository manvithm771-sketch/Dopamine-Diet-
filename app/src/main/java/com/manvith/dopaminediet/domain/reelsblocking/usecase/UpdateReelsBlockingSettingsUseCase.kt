package com.manvith.dopaminediet.domain.reelsblocking.usecase

import com.manvith.dopaminediet.domain.reelsblocking.model.ReelsBlockingSettings
import com.manvith.dopaminediet.domain.reelsblocking.repository.ReelsBlockingRepository
import javax.inject.Inject

class UpdateReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    suspend operator fun invoke(settings: ReelsBlockingSettings) {
        repository.updateSettings(settings)
    }
}
