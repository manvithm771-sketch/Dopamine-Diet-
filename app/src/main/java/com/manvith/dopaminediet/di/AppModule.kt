package com.manvith.dopaminediet.di

import com.manvith.dopaminediet.data.appblocking.AppBlockingRepositoryImpl
import com.manvith.dopaminediet.data.appblocking.InstalledAppsRepositoryImpl
import com.manvith.dopaminediet.data.usage.UsageRepositoryImpl
import com.manvith.dopaminediet.data.websiteblocking.WebsiteBlockingRepositoryImpl
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import com.manvith.dopaminediet.domain.usage.repository.UsageRepository
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds @Singleton
    abstract fun bindUsageRepository(implementation: UsageRepositoryImpl): UsageRepository
    @Binds @Singleton
    abstract fun bindInstalledAppsRepository(implementation: InstalledAppsRepositoryImpl): InstalledAppsRepository
    @Binds @Singleton
    abstract fun bindAppBlockingRepository(implementation: AppBlockingRepositoryImpl): AppBlockingRepository
    @Binds @Singleton
    abstract fun bindWebsiteBlockingRepository(implementation: WebsiteBlockingRepositoryImpl): WebsiteBlockingRepository
}
