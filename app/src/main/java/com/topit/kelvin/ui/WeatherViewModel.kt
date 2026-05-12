package com.topit.kelvin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.usecase.GetCurrentLocationUseCase
import com.topit.kelvin.domain.usecase.GetSavedLocationUseCase
import com.topit.kelvin.domain.usecase.ObserveForecastUseCase
import com.topit.kelvin.domain.usecase.RefreshForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getSavedLocation: GetSavedLocationUseCase,
    private val observeForecast: ObserveForecastUseCase,
    private val refreshForecast: RefreshForecastUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    /** Tracks the active forecast collection so it can be cancelled on reload. */
    private var weatherJob: Job? = null

    fun loadWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading

            // Saved city takes priority over GPS
            val location: LocationInfo = getSavedLocation().first()
                ?: getCurrentLocation().getOrElse { e ->
                    _uiState.value = WeatherUiState.Error(e as? AppError ?: AppError.UnknownError(e))
                    return@launch
                }

            observeForecast(location.coords)
                .catch { e ->
                    _uiState.value = WeatherUiState.Error(e as? AppError ?: AppError.UnknownError(e))
                }
                .collect { snapshot ->
                    _uiState.update { current ->
                        val refreshing = (current as? WeatherUiState.Success)?.isRefreshing ?: false
                        WeatherUiState.Success(location, snapshot, refreshing)
                    }
                }
        }
    }

    fun refresh() {
        val current = _uiState.value as? WeatherUiState.Success ?: return
        viewModelScope.launch {
            _uiState.update { (it as WeatherUiState.Success).copy(isRefreshing = true) }
            refreshForecast(current.location.coords)
            _uiState.update { state ->
                if (state is WeatherUiState.Success) state.copy(isRefreshing = false) else state
            }
        }
    }
}
