package com.topit.kelvin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_current")
data class CachedCurrentEntity(
    @PrimaryKey val coordsKey: String,
    val temperature: Double,
    val feelsLike: Double,
    val weatherCode: Int,
    val windSpeedMs: Double,
    val humidityPct: Int,
    val isDay: Boolean,
)
