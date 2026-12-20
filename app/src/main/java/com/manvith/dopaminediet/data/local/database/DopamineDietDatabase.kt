package com.manvith.dopaminediet.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.manvith.dopaminediet.data.local.database.dao.AppUsageDao
import com.manvith.dopaminediet.data.local.database.dao.DailyActivityDao
import com.manvith.dopaminediet.data.local.database.dao.DailyUsageDao
import com.manvith.dopaminediet.data.local.database.dao.ReelCountDao
import com.manvith.dopaminediet.data.local.database.entity.AppUsageEntity
import com.manvith.dopaminediet.data.local.database.entity.DailyActivityEntity
import com.manvith.dopaminediet.data.local.database.entity.DailyUsageEntity
import com.manvith.dopaminediet.data.local.database.entity.ReelCountEntity

@Database(
    entities = [
        AppUsageEntity::class,
        DailyUsageEntity::class,
        ReelCountEntity::class,
        DailyActivityEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class DopamineDietDatabase : RoomDatabase() {
    abstract fun appUsageDao(): AppUsageDao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun reelCountDao(): ReelCountDao
    abstract fun dailyActivityDao(): DailyActivityDao
}
