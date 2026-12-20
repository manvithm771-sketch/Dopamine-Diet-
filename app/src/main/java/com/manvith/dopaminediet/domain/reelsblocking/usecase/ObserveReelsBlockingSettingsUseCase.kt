package com.manvith.dopaminediet.domain.reelsblocking.usecase

import com.manvith.dopaminediet.domain.reelsblocking.repository.ReelsBlockingRepository
import javax.inject.Inject

class ObserveReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    operator fun invoke() = repository.observeSettings()
}
