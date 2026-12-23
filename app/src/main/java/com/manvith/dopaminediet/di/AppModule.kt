package com.manvith.dopaminediet.di

import com.manvith.dopaminediet.data.repository.AppBlockingRepositoryImpl
import com.manvith.dopaminediet.data.repository.AppLimitRepositoryImpl
import com.manvith.dopaminediet.data.repository.InstalledAppsRepositoryImpl
import com.manvith.dopaminediet.data.repository.ReelsCounterRepositoryImpl
import com.manvith.dopaminediet.data.repository.ReelsBlockingRepositoryImpl
import com.manvith.dopaminediet.data.repository.ShortsBlockingRepositoryImpl
import com.manvith.dopaminediet.data.repository.ScreenTimeRepositoryImpl
import com.manvith.dopaminediet.data.repository.WebsiteBlockingRepositoryImpl
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import com.manvith.dopaminediet.domain.appblocking.repository.InstalledAppsRepository
import com.manvith.dopaminediet.domain.shortform.repository.ReelsCounterRepository
import com.manvith.dopaminediet.domain.shortformblocking.reels.repository.ReelsBlockingRepository
import com.manvith.dopaminediet.domain.shortformblocking.shorts.repository.ShortsBlockingRepository
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindScreenTimeRepository(implementation: ScreenTimeRepositoryImpl): ScreenTimeRepository

    @Binds
    @Singleton
    abstract fun bindReelsCounterRepository(implementation: ReelsCounterRepositoryImpl): ReelsCounterRepository

    @Binds
    @Singleton
    abstract fun bindReelsBlockingRepository(implementation: ReelsBlockingRepositoryImpl): ReelsBlockingRepository

    @Binds
    @Singleton
    abstract fun bindShortsBlockingRepository(implementation: ShortsBlockingRepositoryImpl): ShortsBlockingRepository

    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(implementation: InstalledAppsRepositoryImpl): InstalledAppsRepository

    @Binds
    @Singleton
    abstract fun bindAppBlockingRepository(implementation: AppBlockingRepositoryImpl): AppBlockingRepository

    @Binds
    @Singleton
    abstract fun bindAppLimitRepository(implementation: AppLimitRepositoryImpl): AppLimitRepository

    @Binds
    @Singleton
    abstract fun bindWebsiteBlockingRepository(implementation: WebsiteBlockingRepositoryImpl): WebsiteBlockingRepository
}
