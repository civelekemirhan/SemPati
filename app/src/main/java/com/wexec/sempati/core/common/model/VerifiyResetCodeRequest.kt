package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifiyResetCodeRequest(
    @SerialName("email")
    val email: String,
    @SerialName("code")
    val code: String
)