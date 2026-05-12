package com.topit.kelvin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.model.PlaceResult
import com.topit.kelvin.domain.usecase.SaveLocationUseCase
import com.topit.kelvin.domain.usecase.SearchPlacesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class PlacesViewModel @Inject constructor(
    private val searchPlaces: SearchPlacesUseCase,
    private val saveLocation: SaveLocationUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlacesUiState>(PlacesUiState.Idle)
    val uiState: StateFlow<PlacesUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Emits Unit once the selected location has been persisted. */
    private val _locationSaved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val locationSaved: SharedFlow<Unit> = _locationSaved.asSharedFlow()

    init {
        viewModelScope.launch {
            _query
                .debounce(350)
                .distinctUntilChanged()
                .collect { q ->
                    if (q.isBlank()) {
                        _uiState.value = PlacesUiState.Idle
                        return@collect
                    }
                    _uiState.value = PlacesUiState.Loading
                    searchPlaces(q)
                        .onSuccess { results ->
                            _uiState.value =
                                if (results.isEmpty()) PlacesUiState.Empty
                                else PlacesUiState.Results(results)
                        }
                        .onFailure { _uiState.value = PlacesUiState.Error }
                }
        }
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onPlaceSelected(place: PlaceResult) {
        viewModelScope.launch {
            saveLocation(
                LocationInfo(
                    coords = Coordinates(place.coords.lat, place.coords.lon),
                    cityName = place.name,
                )
            )
            _locationSaved.emit(Unit)
        }
    }
}
