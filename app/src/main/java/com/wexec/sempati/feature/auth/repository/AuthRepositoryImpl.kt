package com.wexec.sempati.feature.auth.repository

import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.core.common.model.LoginRequest
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import com.wexec.sempati.core.common.model.RegisterRequest
import com.wexec.sempati.core.common.model.TokenResponse
import com.wexec.sempati.core.common.model.VerifiyResetCodeRequest
import com.wexec.sempati.core.common.model.VerifyResetCodeResponse
import com.wexec.sempati.core.common.model.VerifyResetPassRequest
import com.wexec.sempati.feature.auth.login.LoginResponse
import com.wexec.sempati.feature.auth.register.GenderType
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val dataStoreManager: DataStoreManager
) :
    AuthRepository, CoreRepository() {

    override suspend fun login(
        username: String,
        password: String
    ): BaseResponse<LoginResponse> {
        return safeApiCall {
            authApiService.login(LoginRequest(username, password))
        }
    }

    override suspend fun register(
        username: String,
        password: String,
        confirmPassword: String,
        email: String,
        gender: GenderType
    ): BaseResponse<String> {
        return safeApiCall {
            authApiService.register(
                RegisterRequest(
                    username,
                    password,
                    confirmPassword,
                    email,
                    gender
                )
            )
        }
    }

    override suspend fun verify(email: String, code: String): BaseResponse<LoginResponse> {
        return safeApiCall {
            authApiService.verify(email, code)
        }
    }

    override suspend fun refreshToken(refreshToken: String): BaseResponse<TokenResponse> {
        return safeApiCall {
            authApiService.refreshToken(RefreshTokenRequest(refreshToken))
        }

    }

    override suspend fun forgotPassword(request: ForgotPasswordRequest): BaseResponse<String> {
        return safeApiCall {
            authApiService.forgotPassword(request)
        }
    }

    override suspend fun resetPassword(
        request: VerifyResetPassRequest
    ): BaseResponse<String> {
        return safeApiCall {
            authApiService.resetPassword(request)
        }
    }

    override suspend fun verifyResetCode(verifyResetCodeRequest: VerifiyResetCodeRequest): BaseResponse<VerifyResetCodeResponse> {
        return safeApiCall {
            authApiService.verifyResetCode(verifyResetCodeRequest)
        }
    }

    override suspend fun updateFcmToken(token: String): BaseResponse<String> {
        return safeApiCall {
            authApiService.updateFcmToken(token)
        }
    }

    override suspend fun deleteFcmToken(): BaseResponse<String> {
        return safeApiCall {
            authApiService.deleteFcmToken()
        }
    }


}