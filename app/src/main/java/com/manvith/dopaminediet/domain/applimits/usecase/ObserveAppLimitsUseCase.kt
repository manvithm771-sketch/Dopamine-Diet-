package com.manvith.dopaminediet.domain.applimits.usecase

import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import javax.inject.Inject

class ObserveAppLimitsUseCase @Inject constructor(private val repository: AppLimitRepository) {
    operator fun invoke() = repository.observeLimits()
}
