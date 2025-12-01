package com.wexec.sempati.core.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyResetCodeResponse(
    @SerialName("resetToken")
    val resetToken: String
)