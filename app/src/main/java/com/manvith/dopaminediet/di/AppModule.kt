package com.manvith.dopaminediet.di

import com.manvith.dopaminediet.data.usage.UsageRepositoryImpl
import com.manvith.dopaminediet.domain.usage.repository.UsageRepository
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
