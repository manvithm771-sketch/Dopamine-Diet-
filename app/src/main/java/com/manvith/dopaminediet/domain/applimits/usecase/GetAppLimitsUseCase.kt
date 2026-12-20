package com.manvith.dopaminediet.domain.applimits.usecase

import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import javax.inject.Inject

class GetAppLimitsUseCase @Inject constructor(private val repository: AppLimitRepository) {
    suspend operator fun invoke() = repository.getLimits()
}
