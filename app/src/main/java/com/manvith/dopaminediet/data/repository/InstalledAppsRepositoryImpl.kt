package com.manvith.dopaminediet.data.repository

import com.manvith.dopaminediet.data.mapper.toDomain
import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import com.manvith.dopaminediet.platform.appblocking.InstalledAppsDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class InstalledAppsRepositoryImpl @Inject constructor(
    private val dataSource: InstalledAppsDataSource
) : InstalledAppsRepository {
    override suspend fun getInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        dataSource.getInstalledApps().map { it.toDomain() }
    }
}
