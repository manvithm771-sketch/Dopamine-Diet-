package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject

class GetBlockedAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke(): Set<String> = repository.getBlockedPackages()
}
