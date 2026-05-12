package com.topit.kelvin.domain.usecase

import app.cash.turbine.test
import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.CurrentWeather
import com.topit.kelvin.domain.model.WeatherCondition
import com.topit.kelvin.domain.model.WeatherSnapshot
import com.topit.kelvin.domain.repository.WeatherRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class ObserveForecastUseCaseTest {

    private val testDispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private val coords = Coordinates(lat = 55.75, lon = 37.62)

    private val fakeSnapshot = WeatherSnapshot(
        current = CurrentWeather(
            temperature = 20.0,
            feelsLike = 18.5,
            condition = WeatherCondition.CLEAR,
            windSpeedMs = 3.5,
            humidityPct = 60,
            isDay = true,
        ),
        daily = emptyList(),
        updatedAt = Instant.now(),
    )

    private val fakeRepository = object : WeatherRepository {
        override fun observeForecast(coords: Coordinates) = flowOf(fakeSnapshot)
        override suspend fun refreshForecast(coords: Coordinates) = Result.success(Unit)
    }

    @Test
    fun `invoke emits snapshot from repository`() = runTest {
        val useCase = ObserveForecastUseCase(fakeRepository)

        useCase(coords).test {
            val item = awaitItem()
            assertEquals(WeatherCondition.CLEAR, item.current.condition)
            assertEquals(20.0, item.current.temperature, 0.001)
            awaitComplete()
        }
    }

    @Test
    fun `invoke delegates to repository with correct coords`() = runTest {
        var capturedCoords: Coordinates? = null
        val capturingRepo = object : WeatherRepository {
            override fun observeForecast(coords: Coordinates) = flowOf(fakeSnapshot).also {
                capturedCoords = coords
            }
            override suspend fun refreshForecast(coords: Coordinates) = Result.success(Unit)
        }

        ObserveForecastUseCase(capturingRepo)(coords).test {
            awaitItem()
            awaitComplete()
        }

        assertEquals(coords, capturedCoords)
    }
}
