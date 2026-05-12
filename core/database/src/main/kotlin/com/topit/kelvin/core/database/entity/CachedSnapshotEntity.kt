package com.topit.kelvin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_snapshot")
data class CachedSnapshotEntity(
    @PrimaryKey val coordsKey: String,
    val updatedAt: Long,
)
