package com.wexec.sempati.feature.auth.repository

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.core.common.model.TokenResponse
import com.wexec.sempati.core.common.model.VerifiyResetCodeRequest
import com.wexec.sempati.core.common.model.VerifyResetCodeResponse
import com.wexec.sempati.core.common.model.VerifyResetPassRequest
import com.wexec.sempati.feature.auth.login.LoginResponse

interface AuthRepository {

    suspend fun login(username: String, password: String): BaseResponse<LoginResponse>
    suspend fun register(
        username: String,
        password: String,
        confirmPassword: String,
        email: String,
        phoneNumber: String
    ): BaseResponse<String>

    suspend fun verify(email: String, code: String): BaseResponse<LoginResponse>

    suspend fun refreshToken(refreshToken: String): BaseResponse<TokenResponse>
    suspend fun forgotPassword(request: ForgotPasswordRequest): BaseResponse<String>
    suspend fun resetPassword(
        request: VerifyResetPassRequest
    ): BaseResponse<String>

    suspend fun verifyResetCode(
        verifyResetCodeRequest: VerifiyResetCodeRequest,
    ): BaseResponse<VerifyResetCodeResponse>
}