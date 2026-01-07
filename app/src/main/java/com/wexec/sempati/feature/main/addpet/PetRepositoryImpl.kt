package com.wexec.sempati.feature.main.addpet

import com.wexec.sempati.core.common.api.PetService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.core.common.model.PostPayload
import com.wexec.sempati.core.common.model.PostResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class PetRepositoryImpl @Inject constructor(
    private val petService: PetService
) : PetRepository, CoreRepository() {

    override suspend fun createPet(
        name: String,
        genus: String,
        breed: String,
        age: Int,
        image: MultipartBody.Part,
        isNeutered: Boolean
    ): BaseResponse<PetDto> {
        return safeApiCall {
            petService.createPet(
                name.toRequestBody(),
                genus.toRequestBody(),
                breed.toRequestBody(),
                age.toString().toRequestBody(),
                image,
                isNeutered.toString().toRequestBody()
            )
        }
    }

    override suspend fun getPets(): BaseResponse<List<PetDto>> {
        return safeApiCall {
            petService.getPets()
        }
    }

    override suspend fun getPetPosts(petId: Int): BaseResponse<PostPayload> {
        return safeApiCall {
            petService.getPetPosts(petId, 0, 100)
        }
    }

    override suspend fun deletePet(petId: Int): BaseResponse<String> {
        return safeApiCall {
            petService.deletePet(petId)
        }
    }

    override suspend fun updatePet(
        petId: Int,
        name: String,
        genus: String,
        breed: String,
        age: Int,
        image: MultipartBody.Part,
        isNeutered: Boolean
    ): BaseResponse<PetDto> {
        return safeApiCall {
            petService.updatePet(
                petId = petId,
                name.toRequestBody(),
                genus.toRequestBody(),
                breed.toRequestBody(),
                age.toString().toRequestBody(),
                image,
                isNeutered.toString().toRequestBody()
            )
        }
    }

    override suspend fun getPetInfoById(petId: Int): BaseResponse<PetDto> {
        return safeApiCall {
            petService.getPetInfoById(petId = petId)
        }
    }


}
