package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.model.GooglePlacesService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GooglePlacesClient {

    private const val BASE_URL = "https://maps.googleapis.com/"

    val api: GooglePlacesService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GooglePlacesService::class.java)
    }
}
