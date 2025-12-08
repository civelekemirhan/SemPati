package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.model.PetDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PetService {

    @GET("pets")
    suspend fun getPets(): List<PetDto>

    @GET("pets/{petId}")
    suspend fun getPetById(@Path("petId") petId: Int): PetDto

    @POST("pets")
    suspend fun createPet(@Body pet: PetDto): PetDto


}