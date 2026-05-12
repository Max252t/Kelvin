package com.topit.kelvin.ui

import androidx.compose.ui.graphics.Color
import com.topit.kelvin.domain.model.WeatherCondition

fun WeatherCondition.emoji(): String = when (this) {
    WeatherCondition.CLEAR -> "☀️"
    WeatherCondition.PARTLY_CLOUDY -> "⛅"
    WeatherCondition.CLOUDY -> "☁️"
    WeatherCondition.FOG -> "🌫️"
    WeatherCondition.DRIZZLE -> "🌦️"
    WeatherCondition.RAIN -> "🌧️"
    WeatherCondition.SNOW -> "❄️"
    WeatherCondition.THUNDERSTORM -> "⛈️"
}

fun WeatherCondition.label(): String = when (this) {
    WeatherCondition.CLEAR -> "Clear"
    WeatherCondition.PARTLY_CLOUDY -> "Partly Cloudy"
    WeatherCondition.CLOUDY -> "Cloudy"
    WeatherCondition.FOG -> "Foggy"
    WeatherCondition.DRIZZLE -> "Drizzle"
    WeatherCondition.RAIN -> "Rain"
    WeatherCondition.SNOW -> "Snow"
    WeatherCondition.THUNDERSTORM -> "Thunderstorm"
}

fun WeatherCondition.gradientColors(isDay: Boolean): List<Color> = when (this) {
    WeatherCondition.CLEAR ->
        if (isDay) listOf(Color(0xFF1565C0), Color(0xFF1E88E5), Color(0xFF42A5F5))
        else listOf(Color(0xFF0D0D2B), Color(0xFF1A237E), Color(0xFF283593))
    WeatherCondition.PARTLY_CLOUDY ->
        if (isDay) listOf(Color(0xFF0288D1), Color(0xFF29B6F6), Color(0xFF81D4FA))
        else listOf(Color(0xFF1B2A4A), Color(0xFF263859), Color(0xFF2E4482))
    WeatherCondition.CLOUDY ->
        listOf(Color(0xFF37474F), Color(0xFF546E7A), Color(0xFF78909C))
    WeatherCondition.FOG ->
        listOf(Color(0xFF546E7A), Color(0xFF78909C), Color(0xFFB0BEC5))
    WeatherCondition.DRIZZLE ->
        listOf(Color(0xFF1565C0), Color(0xFF1976D2), Color(0xFF42A5F5))
    WeatherCondition.RAIN ->
        listOf(Color(0xFF0D47A1), Color(0xFF1565C0), Color(0xFF1976D2))
    WeatherCondition.SNOW ->
        listOf(Color(0xFF455A64), Color(0xFF607D8B), Color(0xFFB0BEC5))
    WeatherCondition.THUNDERSTORM ->
        listOf(Color(0xFF212121), Color(0xFF263238), Color(0xFF37474F))
}
