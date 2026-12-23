package com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase

import com.manvith.dopaminediet.domain.shortformblocking.shorts.repository.ShortsBlockingRepository
import javax.inject.Inject

class ObserveShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    operator fun invoke() = repository.observeSettings()
}
