package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyResetPassRequest(
    @SerialName("resetToken")
    val resetToken: String,
    @SerialName("newPassword")
    val newPassword: String
)