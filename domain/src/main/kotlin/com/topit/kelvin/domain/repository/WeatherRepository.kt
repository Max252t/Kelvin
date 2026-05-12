package com.topit.kelvin.domain.repository

import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    /** Immediately emits cached data; triggers a background refresh if stale. */
    fun observeForecast(coords: Coordinates): Flow<WeatherSnapshot>

    /** Fetches fresh data from the network and updates the cache. */
    suspend fun refreshForecast(coords: Coordinates): Result<Unit>
}
