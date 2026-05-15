package com.topit.kelvin.domain.usecase

import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.repository.PlacesRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SaveLocationUseCase @Inject constructor(
    private val repository: PlacesRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend operator fun invoke(location: LocationInfo) =
        withContext(dispatchers.io) { repository.saveSelectedLocation(location) }
}
