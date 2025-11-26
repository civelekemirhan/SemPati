package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.LoginRequest
import com.wexec.sempati.core.common.model.RegisterRequest
import com.wexec.sempati.core.common.model.User
import com.wexec.sempati.core.common.util.ApiConstants
import com.wexec.sempati.feature.auth.login.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST(ApiConstants.Auth.LOGIN)
    suspend fun login(@Body user: LoginRequest): ApiResponse<LoginResponse>

    @POST(ApiConstants.Auth.REGISTER)
    suspend fun register(@Body user: RegisterRequest): ApiResponse<String>

    @POST(ApiConstants.Auth.VERIFY)
    suspend fun verify(token: String): ApiResponse<LoginResponse>

    @POST(ApiConstants.Auth.REFRESH_TOKEN)
    suspend fun refreshToken(refreshToken: String): ApiResponse<User>

    @POST(ApiConstants.Auth.FORGOT_PASSWORD)
    suspend fun forgotPassword(email: String): ApiResponse<User>

    @POST(ApiConstants.Auth.RESET_PASSWORD)
    suspend fun resetPassword(token: String, password: String, confirmPassword: String): ApiResponse<User>


}