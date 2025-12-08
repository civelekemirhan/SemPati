package com.wexec.sempati.core.common.model

import com.wexec.sempati.feature.auth.register.GenderType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    @SerialName("nickname")
    val nickname: String,
    @SerialName("password")
    val password: String,
    @SerialName("confirmPassword")
    val confirmPassword: String,
    @SerialName("email")
    val email: String,
    @SerialName("phoneNumber")
    val gender: GenderType
)