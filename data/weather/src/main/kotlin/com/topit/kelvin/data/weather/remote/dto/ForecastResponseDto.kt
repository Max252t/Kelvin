package com.topit.kelvin.data.weather.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastResponseDto(
    val current: CurrentDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val feelsLike: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windSpeedMs: Double,
    @SerialName("relative_humidity_2m") val humidityPct: Int,
    @SerialName("is_day") val isDay: Int,
)

@Serializable
data class DailyDto(
    @SerialName("time") val dates: List<String>,
    @SerialName("weather_code") val weatherCodes: List<Int>,
    @SerialName("temperature_2m_max") val tempMax: List<Double>,
    @SerialName("temperature_2m_min") val tempMin: List<Double>,
    @SerialName("precipitation_sum") val precipitation: List<Double>,
    val sunrise: List<String>,
    val sunset: List<String>,
)
