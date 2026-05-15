package com.topit.kelvin.domain.usecase

import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.repository.PlacesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavedLocationUseCase @Inject constructor(
    private val repository: PlacesRepository,
) {
    operator fun invoke(): Flow<LocationInfo?> = repository.observeSavedLocation()
}
