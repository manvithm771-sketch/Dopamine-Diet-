package com.manvith.dopaminediet.domain.reelsblocking.usecase

import com.manvith.dopaminediet.domain.reelsblocking.repository.ReelsBlockingRepository
import javax.inject.Inject

class GetReelsBlockingSettingsUseCase @Inject constructor(
    private val repository: ReelsBlockingRepository
) {
    suspend operator fun invoke() = repository.getSettings()
}
