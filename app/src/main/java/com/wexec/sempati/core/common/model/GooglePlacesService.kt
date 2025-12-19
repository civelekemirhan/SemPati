package com.wexec.sempati.core.common.model

import retrofit2.http.GET
import retrofit2.http.Query


interface GooglePlacesService {
    @GET("maps/api/place/nearbysearch/json")
    suspend fun getNearbyVets(
        @Query("location") location: String,
        @Query("radius") radius: Int = 2000,
        @Query("type") type: String = "veterinary_care",
        @Query("key") apiKey: String
    ): PlacesResponse
}
