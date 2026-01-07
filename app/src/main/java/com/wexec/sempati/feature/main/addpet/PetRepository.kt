package com.wexec.sempati.feature.main.addpet

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.model.PostResponseDto
import okhttp3.MultipartBody

interface PetRepository {
    suspend fun createPet(
        name: String,
        genus: String,
        breed: String,
        age: Int,
        image: MultipartBody.Part,
        isNeutered: Boolean
    ): BaseResponse<PetDto>

    suspend fun getPets(): BaseResponse<List<PetDto>>

    suspend fun getPetPosts(petId: Int): BaseResponse<PostPayload>

    suspend fun deletePet(petId: Int): BaseResponse<String>

    suspend fun updatePet(
        petId: Int,
        name: String,
        genus: String,
        breed: String,
        age: Int,
        image: MultipartBody.Part,
        isNeutered: Boolean
    ): BaseResponse<PetDto>

    suspend fun getPetInfoById(petId: Int): BaseResponse<PetDto>

}
