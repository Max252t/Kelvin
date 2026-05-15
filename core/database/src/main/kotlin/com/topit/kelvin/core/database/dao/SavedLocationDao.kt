package com.topit.kelvin.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.topit.kelvin.core.database.entity.SavedLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedLocationDao {

    @Query("SELECT * FROM saved_location WHERE id = 0")
    fun observeSavedLocation(): Flow<SavedLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedLocationEntity)

    @Query("DELETE FROM saved_location")
    suspend fun clear()
}
