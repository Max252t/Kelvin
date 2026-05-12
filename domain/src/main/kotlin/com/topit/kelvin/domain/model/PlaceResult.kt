package com.topit.kelvin.domain.model

data class PlaceResult(
    val id: Long,
    val name: String,
    val country: String?,
    val region: String?,
    val coords: Coordinates,
)
