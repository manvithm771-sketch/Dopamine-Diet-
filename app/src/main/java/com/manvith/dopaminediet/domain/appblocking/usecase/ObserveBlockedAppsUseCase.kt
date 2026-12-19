package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBlockedAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    operator fun invoke(): Flow<Set<String>> = repository.observeBlockedPackages()
}
