package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.PatchUserPassword
import com.wexec.sempati.core.common.model.PatchUserRequest
import com.wexec.sempati.core.common.model.Post
import com.wexec.sempati.core.common.model.PostItem
import com.wexec.sempati.core.common.model.PostResponseDto
import com.wexec.sempati.core.common.model.UserDto
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ProfileApiService {

    @GET(ApiConstants.User.ME)
    suspend fun getMe(): ApiResponse<UserDto>

    @PATCH(ApiConstants.User.PATCH_ME)
    suspend fun patchMe(
        @Body patchUserRequest: PatchUserRequest
    ): ApiResponse<UserDto>

    @GET(ApiConstants.User.GET_USER_BY_ID)
    suspend fun getUserProfileById(
        @Path("userId") userId: Int
    ): ApiResponse<UserDto>

    @DELETE(ApiConstants.User.DELETE_USER)
    suspend fun deleteUser(): ApiResponse<String>

    @PATCH(ApiConstants.User.PATCH_PASSWORD)
    suspend fun updatePassword(
        @Body patchUserPass: PatchUserPassword
    ): ApiResponse<String>

}