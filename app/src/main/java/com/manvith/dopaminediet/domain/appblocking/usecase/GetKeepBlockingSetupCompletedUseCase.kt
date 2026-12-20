package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject

class GetKeepBlockingSetupCompletedUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke(): Boolean = repository.isKeepBlockingSetupCompleted()
}
