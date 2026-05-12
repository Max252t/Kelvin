package com.topit.kelvin.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class DailyForecast(
    val date: LocalDate,
    val tempMin: Double,
    val tempMax: Double,
    val condition: WeatherCondition,
    val precipitationMm: Double,
    val sunrise: LocalTime,
    val sunset: LocalTime,
)
