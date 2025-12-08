package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.UserDto
import com.wexec.sempati.core.common.util.ApiConstants
import retrofit2.http.GET

interface ProfileApiService {

    @GET(ApiConstants.User.ME)
    suspend fun getMe(): ApiResponse<UserDto>


}