package com.topit.kelvin.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.topit.kelvin.core.database.dao.WeatherDao
import com.topit.kelvin.core.database.entity.CachedCurrentEntity
import com.topit.kelvin.core.database.entity.CachedDailyEntity
import com.topit.kelvin.core.database.entity.CachedSnapshotEntity

@Database(
    entities = [
        CachedSnapshotEntity::class,
        CachedCurrentEntity::class,
        CachedDailyEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class KelvinDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}
