package com.manvith.dopaminediet.di

import android.content.Context
import androidx.room.Room
import com.manvith.dopaminediet.data.local.database.DopamineDietDatabase
import com.manvith.dopaminediet.data.local.database.dao.AppUsageDao
import com.manvith.dopaminediet.data.local.database.dao.DailyActivityDao
import com.manvith.dopaminediet.data.local.database.dao.DailyUsageDao
import com.manvith.dopaminediet.data.local.database.dao.ReelCountDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): DopamineDietDatabase =
        Room.databaseBuilder(
            context,
            DopamineDietDatabase::class.java,
            "dopamine_diet.db"
        ).build()

    @Provides
    fun provideAppUsageDao(database: DopamineDietDatabase): AppUsageDao =
        database.appUsageDao()

    @Provides
    fun provideDailyUsageDao(database: DopamineDietDatabase): DailyUsageDao =
        database.dailyUsageDao()

    @Provides
    fun provideReelCountDao(database: DopamineDietDatabase): ReelCountDao =
        database.reelCountDao()

    @Provides
    fun provideDailyActivityDao(database: DopamineDietDatabase): DailyActivityDao =
        database.dailyActivityDao()
}
