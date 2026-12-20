package com.manvith.dopaminediet.data.repository

import com.manvith.dopaminediet.core.common.dispatcher.DispatchersProvider
import com.manvith.dopaminediet.data.mapper.toDomain
import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import com.manvith.dopaminediet.platform.appblocking.InstalledAppsDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.withContext

@Singleton
class InstalledAppsRepositoryImpl @Inject constructor(
    private val dataSource: InstalledAppsDataSource,
    private val dispatchers: DispatchersProvider
) : InstalledAppsRepository {
    override suspend fun getInstalledApps(): List<InstalledApp> =
        withContext(dispatchers.io) {
            dataSource.getInstalledApps().map { it.toDomain() }
        }
}
