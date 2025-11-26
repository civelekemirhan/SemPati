package com.wexec.sempati.feature.auth.repository

import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.User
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

    suspend fun verify(code: String): BaseResponse<LoginResponse>

    suspend fun refreshToken(refreshToken: String): BaseResponse<User>
    suspend fun forgotPassword(email: String): BaseResponse<User>
    suspend fun resetPassword(
        token: String,
        password: String,
        confirmPassword: String
    ): BaseResponse<User>
}