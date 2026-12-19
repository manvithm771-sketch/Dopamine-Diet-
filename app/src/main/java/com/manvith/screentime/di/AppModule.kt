package com.manvith.screentime.di

import com.manvith.screentime.data.usage.UsageRepositoryImpl
import com.manvith.screentime.domain.usage.repository.UsageRepository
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
    abstract fun bindUsageRepository(implementation: UsageRepositoryImpl): UsageRepository
}
