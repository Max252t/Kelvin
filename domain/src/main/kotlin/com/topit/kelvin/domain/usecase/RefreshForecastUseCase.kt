package com.topit.kelvin.domain.usecase

import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.repository.WeatherRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RefreshForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend operator fun invoke(coords: Coordinates): Result<Unit> =
        withContext(dispatchers.io) { repository.refreshForecast(coords) }
}
