package com.topit.kelvin.domain.model

import java.time.Instant

data class WeatherSnapshot(
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
    val updatedAt: Instant,
)
