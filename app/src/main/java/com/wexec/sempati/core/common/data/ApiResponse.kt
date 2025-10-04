package com.wexec.sempati.core.common.data

data class ApiResponse<T>(
    val status: Int,
    val payload: T?,
    val error: BaseError.ApiError?
)
