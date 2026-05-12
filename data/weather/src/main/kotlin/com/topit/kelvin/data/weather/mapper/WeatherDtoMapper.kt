package com.topit.kelvin.data.weather.mapper

import com.topit.kelvin.core.database.entity.CachedCurrentEntity
import com.topit.kelvin.core.database.entity.CachedDailyEntity
import com.topit.kelvin.core.database.relation.SnapshotWithDetails
import com.topit.kelvin.data.weather.remote.dto.CurrentDto
import com.topit.kelvin.data.weather.remote.dto.DailyDto
import com.topit.kelvin.data.weather.remote.dto.ForecastResponseDto
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.CurrentWeather
import com.topit.kelvin.domain.model.DailyForecast
import com.topit.kelvin.domain.model.WeatherCondition
import com.topit.kelvin.domain.model.WeatherSnapshot
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class WeatherDtoMapper @Inject constructor() {

    fun toCurrentEntity(coordsKey: String, dto: CurrentDto): CachedCurrentEntity =
        CachedCurrentEntity(
            coordsKey = coordsKey,
            temperature = dto.temperature,
            feelsLike = dto.feelsLike,
            weatherCode = dto.weatherCode,
            windSpeedMs = dto.windSpeedMs,
            humidityPct = dto.humidityPct,
            isDay = dto.isDay == 1,
        )

    fun toDailyEntities(coordsKey: String, dto: DailyDto): List<CachedDailyEntity> =
        dto.dates.indices.map { i ->
            CachedDailyEntity(
                coordsKey = coordsKey,
                date = dto.dates[i],
                tempMin = dto.tempMin[i],
                tempMax = dto.tempMax[i],
                weatherCode = dto.weatherCodes[i],
                precipitationMm = dto.precipitation[i],
                sunrise = dto.sunrise[i],
                sunset = dto.sunset[i],
            )
        }

    fun toDomain(db: SnapshotWithDetails): WeatherSnapshot {
        val current = requireNotNull(db.current) { "Missing current entity for ${db.snapshot.coordsKey}" }
        return WeatherSnapshot(
            current = CurrentWeather(
                temperature = current.temperature,
                feelsLike = current.feelsLike,
                condition = wmoCodeToCondition(current.weatherCode),
                windSpeedMs = current.windSpeedMs,
                humidityPct = current.humidityPct,
                isDay = current.isDay,
            ),
            daily = db.daily
                .sortedBy { it.date }
                .map { entity ->
                    DailyForecast(
                        date = LocalDate.parse(entity.date),
                        tempMin = entity.tempMin,
                        tempMax = entity.tempMax,
                        condition = wmoCodeToCondition(entity.weatherCode),
                        precipitationMm = entity.precipitationMm,
                        sunrise = parseTime(entity.sunrise),
                        sunset = parseTime(entity.sunset),
                    )
                },
            updatedAt = Instant.ofEpochMilli(db.snapshot.updatedAt),
        )
    }

    fun wmoCodeToCondition(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition.CLEAR
        1, 2 -> WeatherCondition.PARTLY_CLOUDY
        3 -> WeatherCondition.CLOUDY
        45, 48 -> WeatherCondition.FOG
        51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
        95, 96, 99 -> WeatherCondition.THUNDERSTORM
        else -> WeatherCondition.CLOUDY
    }

    // Open-Meteo returns sunrise/sunset as "YYYY-MM-DDTHH:mm" ISO local datetime
    private fun parseTime(isoDatetime: String): LocalTime =
        LocalDateTime.parse(isoDatetime, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalTime()
}
