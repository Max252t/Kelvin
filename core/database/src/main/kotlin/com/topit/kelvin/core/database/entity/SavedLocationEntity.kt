package com.topit.kelvin.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Stores exactly one row — the manually selected city. */
@Entity(tableName = "saved_location")
data class SavedLocationEntity(
    @PrimaryKey val id: Int = 0,   // always 0 — single-row table
    val lat: Double,
    val lon: Double,
    val cityName: String?,
)
