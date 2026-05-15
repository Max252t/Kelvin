package com.topit.kelvin.domain.repository

import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.model.PlaceResult
import kotlinx.coroutines.flow.Flow

interface PlacesRepository {

    /** Returns live search results for the given query string. */
    suspend fun searchPlaces(query: String): Result<List<PlaceResult>>

    /** Persists the manually selected city as the active location. */
    suspend fun saveSelectedLocation(location: LocationInfo)

    /** Emits the currently saved location (null if none). */
    fun observeSavedLocation(): Flow<LocationInfo?>
}
