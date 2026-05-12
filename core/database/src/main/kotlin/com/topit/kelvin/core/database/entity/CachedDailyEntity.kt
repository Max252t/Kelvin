package com.topit.kelvin.core.database.entity

import androidx.room.Entity

// "YYYY-MM-DD" ISO date stored as String to avoid desugaring in the entity layer
@Entity(
    tableName = "cached_daily",
    primaryKeys = ["coordsKey", "date"],
)
data class CachedDailyEntity(
    val coordsKey: String,
    val date: String,
    val tempMin: Double,
    val tempMax: Double,
    val weatherCode: Int,
    val precipitationMm: Double,
    val sunrise: String,
    val sunset: String,
)
