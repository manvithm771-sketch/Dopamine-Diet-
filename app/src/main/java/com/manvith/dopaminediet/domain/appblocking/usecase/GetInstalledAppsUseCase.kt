package com.manvith.dopaminediet.domain.appblocking.usecase

import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val repository: InstalledAppsRepository
) {
    suspend operator fun invoke(): List<InstalledApp> = repository.getInstalledApps()
}
