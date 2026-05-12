package com.topit.kelvin.domain.usecase

import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.WeatherSnapshot
import com.topit.kelvin.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    operator fun invoke(coords: Coordinates): Flow<WeatherSnapshot> =
        repository.observeForecast(coords)
}
