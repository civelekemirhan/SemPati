package com.wexec.sempati.feature.main.addpost

import com.wexec.sempati.core.common.api.AddPostApiService
import com.wexec.sempati.core.common.api.PetService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.PostResponseDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject


class AddPostRepositoryImpl @Inject constructor(
    private val apiService: AddPostApiService,
) : AddPostRepository, CoreRepository() {

    override suspend fun createPost(state: AddPostDataState): BaseResponse<PostResponseDto> {
        return safeApiCall {
            apiService.createPost(
                description = state.description.toRequestBody(),
                type = state.selectedPostType.type.toRequestBody(),
                latitude = state.latitude?.toRequestBody(),
                longitude = state.longitude?.toRequestBody(),
                address = null,
                images = state.selectedMediaParts,
                taggedPetIds = state.selectedAnimals.mapNotNull { it.id }
            )
        }
    }

}