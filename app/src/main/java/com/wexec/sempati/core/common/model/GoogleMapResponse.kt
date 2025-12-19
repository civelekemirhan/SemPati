package com.wexec.sempati.core.common.model

data class PlacesResponse(
    val results: List<PlaceResult>
)

data class PlaceResult(
    val name: String,
    val geometry: Geometry,
    val vicinity: String?
)

data class Geometry(
    val location: LatLngDto
)

data class LatLngDto(
    val lat: Double,
    val lng: Double
)
