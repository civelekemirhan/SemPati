package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.User
import com.wexec.sempati.core.common.util.ApiConstant
import retrofit2.http.POST

interface AuthApiService {

    @POST(ApiConstant.LOGIN_URL)
    suspend fun login(user: User): ApiResponse<User>

    @POST(ApiConstant.REGISTER_URL)
    suspend fun register(user: User): ApiResponse<User>

    @POST(ApiConstant.REFRESH_TOKEN_URL)
    suspend fun refreshToken(refreshToken: String): ApiResponse<User>

    @POST(ApiConstant.FORGOT_PASSWORD_URL)
    suspend fun forgotPassword(email:String): ApiResponse<User>

    @POST(ApiConstant.RESET_PASSWORD_URL)
    suspend fun resetPassword(token: String, password: String, confirmPassword: String): ApiResponse<User>

}