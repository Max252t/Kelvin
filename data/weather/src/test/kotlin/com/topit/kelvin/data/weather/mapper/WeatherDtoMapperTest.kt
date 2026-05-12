package com.topit.kelvin.data.weather.mapper

import com.topit.kelvin.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherDtoMapperTest {

    private val mapper = WeatherDtoMapper()

    @Test
    fun `WMO 0 maps to CLEAR`() =
        assertEquals(WeatherCondition.CLEAR, mapper.wmoCodeToCondition(0))

    @Test
    fun `WMO 1 and 2 map to PARTLY_CLOUDY`() {
        assertEquals(WeatherCondition.PARTLY_CLOUDY, mapper.wmoCodeToCondition(1))
        assertEquals(WeatherCondition.PARTLY_CLOUDY, mapper.wmoCodeToCondition(2))
    }

    @Test
    fun `WMO 3 maps to CLOUDY`() =
        assertEquals(WeatherCondition.CLOUDY, mapper.wmoCodeToCondition(3))

    @Test
    fun `WMO 45 and 48 map to FOG`() {
        assertEquals(WeatherCondition.FOG, mapper.wmoCodeToCondition(45))
        assertEquals(WeatherCondition.FOG, mapper.wmoCodeToCondition(48))
    }

    @Test
    fun `WMO drizzle codes map to DRIZZLE`() {
        for (code in listOf(51, 53, 55, 56, 57)) {
            assertEquals("WMO $code", WeatherCondition.DRIZZLE, mapper.wmoCodeToCondition(code))
        }
    }

    @Test
    fun `WMO rain codes map to RAIN`() {
        for (code in listOf(61, 63, 65, 66, 67, 80, 81, 82)) {
            assertEquals("WMO $code", WeatherCondition.RAIN, mapper.wmoCodeToCondition(code))
        }
    }

    @Test
    fun `WMO snow codes map to SNOW`() {
        for (code in listOf(71, 73, 75, 77, 85, 86)) {
            assertEquals("WMO $code", WeatherCondition.SNOW, mapper.wmoCodeToCondition(code))
        }
    }

    @Test
    fun `WMO 95 96 99 map to THUNDERSTORM`() {
        for (code in listOf(95, 96, 99)) {
            assertEquals("WMO $code", WeatherCondition.THUNDERSTORM, mapper.wmoCodeToCondition(code))
        }
    }

    @Test
    fun `unknown WMO code defaults to CLOUDY`() =
        assertEquals(WeatherCondition.CLOUDY, mapper.wmoCodeToCondition(999))
}
