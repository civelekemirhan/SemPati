package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.model.PostResponseDto
import com.wexec.sempati.core.common.util.ApiConstants
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PetService {

    @GET(ApiConstants.Pet.GET_MY_PETS)
    suspend fun getPets(): ApiResponse<List<PetDto>>

    @GET("pets/{petId}")
    suspend fun getPetById(@Path("petId") petId: Int): ApiResponse<PetDto>

    @Multipart
    @POST(ApiConstants.Pet.ADD)
    suspend fun createPet(
        @Part("name") name: RequestBody,
        @Part("genus") genus: RequestBody,
        @Part("breed") breed: RequestBody,
        @Part("age") age: RequestBody,
        @Part image: MultipartBody.Part,
        @Part("isNeutered") isNeutered: RequestBody
    ): ApiResponse<PetDto>


    @GET(ApiConstants.Pet.GET_PET_POSTS)
    suspend fun getPetPosts(
        @Path("petId") petId: Int, @Query("page") page: Int = 0, @Query("size") size: Int = 100
    ): ApiResponse<PostPayload>

    @DELETE(ApiConstants.Pet.DELETE_PET)
    suspend fun deletePet(
        @Path("petId") petId: Int
    ): ApiResponse<String>

    @Multipart
    @PATCH(ApiConstants.Pet.UPDATE_PET)
    suspend fun updatePet(
        @Path("petId") petId: Int,
        @Part("name") name: RequestBody,
        @Part("genus") genus: RequestBody,
        @Part("breed") breed: RequestBody,
        @Part("age") age: RequestBody,
        @Part image: MultipartBody.Part,
        @Part("isNeutered") isNeutered: RequestBody
    ): ApiResponse<PetDto>

    @GET(ApiConstants.Pet.GET_PET_BY_ID)
    suspend fun getPetInfoById(@Path("petId") petId: Int): ApiResponse<PetDto>
}