package com.manvith.dopaminediet.domain.applimits.usecase

import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import javax.inject.Inject

class RemoveAppLimitUseCase @Inject constructor(private val repository: AppLimitRepository) {
    suspend operator fun invoke(packageName: String) = repository.removeLimit(packageName)
}
