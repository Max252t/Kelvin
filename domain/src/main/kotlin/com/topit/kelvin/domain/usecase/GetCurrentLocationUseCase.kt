package com.topit.kelvin.domain.usecase

import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.repository.LocationRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val repository: LocationRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend operator fun invoke(): Result<LocationInfo> =
        withContext(dispatchers.io) { repository.getCurrentLocation() }
}
