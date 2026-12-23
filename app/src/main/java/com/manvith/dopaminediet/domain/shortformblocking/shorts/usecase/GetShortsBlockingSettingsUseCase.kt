package com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase

import com.manvith.dopaminediet.domain.shortformblocking.shorts.repository.ShortsBlockingRepository
import javax.inject.Inject

class GetShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    suspend operator fun invoke() = repository.getSettings()
}
