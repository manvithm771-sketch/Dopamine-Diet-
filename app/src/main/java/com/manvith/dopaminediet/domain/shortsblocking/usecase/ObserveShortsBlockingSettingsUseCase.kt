package com.manvith.dopaminediet.domain.shortsblocking.usecase

import com.manvith.dopaminediet.domain.shortsblocking.repository.ShortsBlockingRepository
import javax.inject.Inject

class ObserveShortsBlockingSettingsUseCase @Inject constructor(
    private val repository: ShortsBlockingRepository
) {
    operator fun invoke() = repository.observeSettings()
}
