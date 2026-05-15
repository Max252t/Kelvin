package com.topit.kelvin.data.weather.repository

import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.core.database.dao.WeatherDao
import com.topit.kelvin.core.database.entity.CachedSnapshotEntity
import com.topit.kelvin.data.weather.mapper.WeatherDtoMapper
import com.topit.kelvin.data.weather.remote.OpenMeteoApi
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.WeatherSnapshot
import com.topit.kelvin.domain.repository.WeatherRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val dao: WeatherDao,
    private val mapper: WeatherDtoMapper,
    private val dispatchers: DispatcherProvider,
) : WeatherRepository {

    override fun observeForecast(coords: Coordinates): Flow<WeatherSnapshot> = channelFlow {
        val key = coords.toKey()
        val updatedAt = withContext(dispatchers.io) { dao.getUpdatedAt(key) }
        val isStale = updatedAt == null || System.currentTimeMillis() - updatedAt > STALE_THRESHOLD_MS

        if (isStale) {
            launch { refreshForecast(coords) }
        }

        dao.observeSnapshotWithDetails(key)
            .filterNotNull()
            .map { mapper.toDomain(it) }
            .collect { send(it) }

        awaitClose()
    }

    override suspend fun refreshForecast(coords: Coordinates): Result<Unit> =

        withContext(dispatchers.io) {
            runCatching {
                val dto = api.getForecast(coords.lat, coords.lon)
                val key = coords.toKey()
                dao.insertSnapshot(CachedSnapshotEntity(key, System.currentTimeMillis()))
                dao.insertCurrent(mapper.toCurrentEntity(key, dto.current))
                dao.deleteDailyFor(key)
                dao.insertDaily(mapper.toDailyEntities(key, dto.daily))
            }.fold(
                onSuccess = { Result.success(Unit) },
                onFailure = { Result.failure(AppError.NetworkError(it)) },
            )
        }

    companion object {
        private const val STALE_THRESHOLD_MS = 15 * 60 * 1000L

        fun Coordinates.toKey(): String = "%.2f,%.2f".format(lat, lon)
    }
}
