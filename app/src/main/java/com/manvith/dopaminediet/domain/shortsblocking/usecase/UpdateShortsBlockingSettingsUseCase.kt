package com.manvith.dopaminediet.domain.shortsblocking.usecase

import com.manvith.dopaminediet.domain.shortsblocking.model.ShortsBlockingSettings
import com.manvith.dopaminediet.domain.shortsblocking.repository.ShortsBlockingRepository
import javax.inject.Inject

class UpdateShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    suspend operator fun invoke(settings: ShortsBlockingSettings) {
        repository.updateSettings(settings)
    }
}
