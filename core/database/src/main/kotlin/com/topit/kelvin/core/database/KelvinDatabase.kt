package com.topit.kelvin.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.topit.kelvin.core.database.dao.SavedLocationDao
import com.topit.kelvin.core.database.dao.WeatherDao
import com.topit.kelvin.core.database.entity.CachedCurrentEntity
import com.topit.kelvin.core.database.entity.CachedDailyEntity
import com.topit.kelvin.core.database.entity.CachedSnapshotEntity
import com.topit.kelvin.core.database.entity.SavedLocationEntity

@Database(
    entities = [
        CachedSnapshotEntity::class,
        CachedCurrentEntity::class,
        CachedDailyEntity::class,
        SavedLocationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class KelvinDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun savedLocationDao(): SavedLocationDao
}
