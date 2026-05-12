package com.topit.kelvin.domain.usecase

import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.PlaceResult
import com.topit.kelvin.domain.repository.PlacesRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SearchPlacesUseCase @Inject constructor(
    private val repository: PlacesRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend operator fun invoke(query: String): Result<List<PlaceResult>> =
        withContext(dispatchers.io) { repository.searchPlaces(query.trim()) }
}
