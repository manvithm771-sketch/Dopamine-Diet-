package com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase

import com.manvith.dopaminediet.domain.shortformblocking.shorts.model.ShortsBlockingSettings
import com.manvith.dopaminediet.domain.shortformblocking.shorts.repository.ShortsBlockingRepository
import javax.inject.Inject

class UpdateShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    suspend operator fun invoke(settings: ShortsBlockingSettings) {
        repository.updateSettings(settings)
    }
}
