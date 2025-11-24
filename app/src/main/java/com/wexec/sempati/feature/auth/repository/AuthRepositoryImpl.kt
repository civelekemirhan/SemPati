package com.wexec.sempati.feature.auth.repository

import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.CoreRepository
import com.wexec.sempati.core.common.model.User
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(private val authApiService: AuthApiService) :
    AuthRepository, CoreRepository() {

    override suspend fun login(
        username: String,
        password: String
    ): BaseResponse<User> {
        return safeApiCall {
            authApiService.login(User(username, password))
        }
    }

    override suspend fun register(
        username: String,
        password: String,
        confirmPassword: String,
        email: String,
        phoneNumber: String
    ): BaseResponse<User> {
        return safeApiCall {
            authApiService.register(User(username, password, confirmPassword, email, phoneNumber))
        }
    }

    override suspend fun refreshToken(refreshToken: String): BaseResponse<User> {
        return safeApiCall {
            authApiService.refreshToken(refreshToken)
        }

    }

    override suspend fun forgotPassword(email: String): BaseResponse<User> {
        return safeApiCall {
            authApiService.forgotPassword(email)
        }
    }

    override suspend fun resetPassword(
        token: String,
        password: String,
        confirmPassword: String
    ): BaseResponse<User> {
        return safeApiCall {
            authApiService.resetPassword(token, password, confirmPassword)
        }
    }

}