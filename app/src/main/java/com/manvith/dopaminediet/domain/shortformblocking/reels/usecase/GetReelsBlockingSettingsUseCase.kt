package com.manvith.dopaminediet.domain.shortformblocking.reels.usecase

import com.manvith.dopaminediet.domain.shortformblocking.reels.repository.ReelsBlockingRepository
import javax.inject.Inject

class GetReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    suspend operator fun invoke() = repository.getSettings()
}
