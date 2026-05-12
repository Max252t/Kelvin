package com.topit.kelvin.domain.repository

import com.topit.kelvin.domain.model.LocationInfo
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<LocationInfo>
    fun observeLocation(): Flow<LocationInfo>
}
