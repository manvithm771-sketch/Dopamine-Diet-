package com.manvith.dopaminediet.di

import com.manvith.dopaminediet.data.appblocking.AppBlockingRepositoryImpl
import com.manvith.dopaminediet.data.appblocking.InstalledAppsRepositoryImpl
import com.manvith.dopaminediet.data.screentime.ScreenTimeRepositoryImpl
import com.manvith.dopaminediet.data.reelscounter.ReelsCounterRepositoryImpl
import com.manvith.dopaminediet.data.websiteblocking.WebsiteBlockingRepositoryImpl
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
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
    abstract fun bindScreenTimeRepository(implementation: ScreenTimeRepositoryImpl): ScreenTimeRepository
    @Binds @Singleton
    abstract fun bindReelsCounterRepository(implementation: ReelsCounterRepositoryImpl): ReelsCounterRepository
    @Binds @Singleton
    abstract fun bindInstalledAppsRepository(implementation: InstalledAppsRepositoryImpl): InstalledAppsRepository
    @Binds @Singleton
    abstract fun bindAppBlockingRepository(implementation: AppBlockingRepositoryImpl): AppBlockingRepository
    @Binds @Singleton
    abstract fun bindWebsiteBlockingRepository(implementation: WebsiteBlockingRepositoryImpl): WebsiteBlockingRepository
}
