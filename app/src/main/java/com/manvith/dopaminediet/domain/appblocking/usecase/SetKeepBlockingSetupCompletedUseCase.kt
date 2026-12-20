package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject

class SetKeepBlockingSetupCompletedUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke(completed: Boolean) {
        repository.setKeepBlockingSetupCompleted(completed)
    }
}
