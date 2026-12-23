package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject

class SetAppBlockedUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke(
        packageName: String,
        isBlocked: Boolean,
        expiresAtMillis: Long? = null
    ) {
        repository.setAppBlocked(packageName, isBlocked, expiresAtMillis)
    }
}
