package com.manvith.dopaminediet.domain.appblocking.repository

import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp

interface InstalledAppsRepository {
    suspend fun getInstalledApps(): List<InstalledApp>
}
