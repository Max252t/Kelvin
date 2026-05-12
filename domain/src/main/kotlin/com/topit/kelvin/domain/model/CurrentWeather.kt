package com.topit.kelvin.domain.model

data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val condition: WeatherCondition,
    val windSpeedMs: Double,
    val humidityPct: Int,
    val isDay: Boolean,
)
