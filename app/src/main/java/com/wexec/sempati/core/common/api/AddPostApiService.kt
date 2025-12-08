package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PostResponseDto
import com.wexec.sempati.core.common.util.ApiConstants
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface AddPostApiService {

    @Multipart
    @POST(ApiConstants.Post.BASE) // Endpointini buraya yaz
    suspend fun createPost(
        @Part("description") description: RequestBody,
        @Part("type") type: RequestBody, // "NORMAL" vb.
        @Part("latitude") latitude: RequestBody?,
        @Part("longitude") longitude: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part images: List<MultipartBody.Part>,
        @Part("taggedPetIds") taggedPetIds: List<Long>?
    ): ApiResponse<PostResponseDto>

}