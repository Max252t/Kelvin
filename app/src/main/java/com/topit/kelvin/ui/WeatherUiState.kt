package com.topit.kelvin.ui

import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.model.WeatherSnapshot

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val location: LocationInfo,
        val snapshot: WeatherSnapshot,
        val isRefreshing: Boolean = false,
    ) : WeatherUiState
    data class Error(val error: AppError) : WeatherUiState
}
