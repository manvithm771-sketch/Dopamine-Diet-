package com.manvith.dopaminediet.domain.applimits.usecase

import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import javax.inject.Inject

class SetAppLimitUseCase @Inject constructor(private val repository: AppLimitRepository) {
    suspend operator fun invoke(packageName: String, limitSeconds: Long) {
        require(limitSeconds > 0L) { "App limit must be greater than zero." }
        repository.setLimit(packageName, limitSeconds)
    }
}
