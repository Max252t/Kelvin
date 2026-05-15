package com.topit.kelvin.data.places.repository

import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.core.database.dao.SavedLocationDao
import com.topit.kelvin.core.database.entity.SavedLocationEntity
import com.topit.kelvin.core.network.GeocodingApi
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.model.PlaceResult
import com.topit.kelvin.domain.repository.PlacesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlacesRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val savedLocationDao: SavedLocationDao,
    private val dispatchers: DispatcherProvider,
) : PlacesRepository {

    override suspend fun searchPlaces(query: String): Result<List<PlaceResult>> =
        withContext(dispatchers.io) {
            if (query.isBlank()) return@withContext Result.success(emptyList())
            runCatching {
                geocodingApi
                    .searchPlaces(query)
                    .results
                    .orEmpty()
                    .map { dto ->
                        PlaceResult(
                            id = dto.id,
                            name = dto.name,
                            country = dto.country,
                            region = dto.admin1,
                            coords = Coordinates(dto.latitude, dto.longitude),
                        )
                    }
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { Result.failure(AppError.NetworkError(it)) },
            )
        }

    override suspend fun saveSelectedLocation(location: LocationInfo) =
        withContext(dispatchers.io) {
            savedLocationDao.upsert(
                SavedLocationEntity(
                    lat = location.coords.lat,
                    lon = location.coords.lon,
                    cityName = location.cityName,
                )
            )
        }

    override fun observeSavedLocation(): Flow<LocationInfo?> =
        savedLocationDao.observeSavedLocation().map { entity ->
            entity?.let {
                LocationInfo(
                    coords = Coordinates(it.lat, it.lon),
                    cityName = it.cityName,
                )
            }
        }
}
