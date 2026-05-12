package com.topit.kelvin.core.network

import com.topit.kelvin.core.network.dto.GeocodingSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApi {

    /**
     * Absolute URL overrides Retrofit's base URL — no second Retrofit instance needed.
     */
    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchPlaces(
        @Query("name") query: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "ru",
        @Query("format") format: String = "json",
    ): GeocodingSearchResponseDto
}
