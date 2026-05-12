package com.topit.kelvin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.topit.kelvin.core.database.entity.CachedCurrentEntity
import com.topit.kelvin.core.database.entity.CachedDailyEntity
import com.topit.kelvin.core.database.entity.CachedSnapshotEntity
import com.topit.kelvin.core.database.relation.SnapshotWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {

    @Transaction
    @Query("SELECT * FROM cached_snapshot WHERE coordsKey = :key")
    fun observeSnapshotWithDetails(key: String): Flow<SnapshotWithDetails?>

    @Query("SELECT updatedAt FROM cached_snapshot WHERE coordsKey = :key")
    suspend fun getUpdatedAt(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(entity: CachedSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrent(entity: CachedCurrentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDaily(entities: List<CachedDailyEntity>)

    @Query("DELETE FROM cached_daily WHERE coordsKey = :key")
    suspend fun deleteDailyFor(key: String)
}
