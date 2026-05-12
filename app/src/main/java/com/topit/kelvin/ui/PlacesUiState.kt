package com.topit.kelvin.ui

import com.topit.kelvin.domain.model.PlaceResult

sealed interface PlacesUiState {
    data object Idle : PlacesUiState
    data object Loading : PlacesUiState
    data class Results(val places: List<PlaceResult>) : PlacesUiState
    data object Empty : PlacesUiState
    data object Error : PlacesUiState
}
