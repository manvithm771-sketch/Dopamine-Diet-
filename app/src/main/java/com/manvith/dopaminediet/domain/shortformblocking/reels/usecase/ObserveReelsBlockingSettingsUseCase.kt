package com.manvith.dopaminediet.domain.shortformblocking.reels.usecase

import com.manvith.dopaminediet.domain.shortformblocking.reels.repository.ReelsBlockingRepository
import javax.inject.Inject

class ObserveReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    operator fun invoke() = repository.observeSettings()
}
