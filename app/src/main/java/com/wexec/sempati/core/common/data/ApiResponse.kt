package com.wexec.sempati.core.common.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    @SerialName("code")
    val code: Int,

    @SerialName("payload")
    val payload: T?,

    @SerialName("error")
    val error: ErrorDto?
)

@Serializable
data class ErrorDto(
    @SerialName("message")
    val message: String?,

    @SerialName("internalCode")
    val internalCode: String?,

    @SerialName("errorCode")
    val errorCode: Int?
)
