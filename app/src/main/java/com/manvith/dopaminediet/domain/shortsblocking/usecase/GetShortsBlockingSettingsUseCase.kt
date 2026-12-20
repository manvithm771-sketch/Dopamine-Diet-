package com.manvith.dopaminediet.domain.shortsblocking.usecase

import com.manvith.dopaminediet.domain.shortsblocking.repository.ShortsBlockingRepository
import javax.inject.Inject

class GetShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    suspend operator fun invoke() = repository.getSettings()
}
