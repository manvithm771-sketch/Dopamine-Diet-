package com.manvith.dopaminediet.di

import com.manvith.dopaminediet.core.common.dispatcher.DefaultDispatchersProvider
import com.manvith.dopaminediet.core.common.dispatcher.DispatchersProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DispatcherModule {

    @Binds
    @Singleton
    abstract fun bindDispatchersProvider(
        implementation: DefaultDispatchersProvider
    ): DispatchersProvider
}
