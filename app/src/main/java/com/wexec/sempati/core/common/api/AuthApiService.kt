package com.wexec.sempati.core.common.api

import com.wexec.sempati.core.common.data.ApiResponse
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.core.common.model.LoginRequest
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import com.wexec.sempati.core.common.model.RegisterRequest
import com.wexec.sempati.core.common.model.TokenResponse
import com.wexec.sempati.core.common.model.VerifiyResetCodeRequest
import com.wexec.sempati.core.common.model.VerifyResetCodeResponse
import com.wexec.sempati.core.common.model.VerifyResetPassRequest
import com.wexec.sempati.core.common.util.ApiConstants
import com.wexec.sempati.feature.auth.login.LoginResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApiService {

    @POST(ApiConstants.Auth.LOGIN)
    suspend fun login(@Body user: LoginRequest): ApiResponse<LoginResponse>

    @POST(ApiConstants.Auth.REGISTER)
    suspend fun register(@Body user: RegisterRequest): ApiResponse<String>

    @POST(ApiConstants.Auth.VERIFY)
    suspend fun verify(
        @Query("email") email: String,
        @Query("code") code: String
    ): ApiResponse<LoginResponse>

    @POST(ApiConstants.Auth.REFRESH_TOKEN)
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<TokenResponse>

    @POST(ApiConstants.Auth.FORGOT_PASSWORD)
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): ApiResponse<String>

    @PATCH(ApiConstants.Auth.RESET_PASSWORD)
    suspend fun resetPassword(
        @Body request: VerifyResetPassRequest
    ): ApiResponse<String>

    @POST(ApiConstants.Auth.VERIFY_RESET_CODE)
    suspend fun verifyResetCode(
        @Body verifyResetCodeRequest: VerifiyResetCodeRequest,
    ): ApiResponse<VerifyResetCodeResponse>

    @POST(ApiConstants.Auth.REFRESH_TOKEN)
    suspend fun refreshTokenSync(@Body request: RefreshTokenRequest): ApiResponse<TokenResponse>

    @PATCH(ApiConstants.Auth.FCM_TOKEN)
    suspend fun updateFcmToken(
        @Query("token") token: String
    ): ApiResponse<String>

    @DELETE(ApiConstants.Auth.FCM_TOKEN)
    suspend fun deleteFcmToken(): ApiResponse<String>

}