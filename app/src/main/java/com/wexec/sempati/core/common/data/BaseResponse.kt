package com.wexec.sempati.core.common.data

import android.util.Log

sealed class BaseResponse<out T> {
    data class Success<T>(val data: T) : BaseResponse<T>()
    data class Error<T>(val error: BaseError) : BaseResponse<T>()
}

fun <T> ApiResponse<T>.toBaseResponse(): BaseResponse<T> {
    return when {
        code == StatusCodeConstant.SUCCESS_CODE && payload != null -> {
            BaseResponse.Success(payload)
        }

        code == StatusCodeConstant.SUCCESS_CODE && payload == null -> {
            BaseResponse.Error(
                BaseError.UndefinedError(
                    errorCode = code,
                    message = "Payload is null",
                    internalCode = "Payload is null"
                )
            )
        }
        else -> {
            Log.d("BaseResponse", "buraya düştü ")
            val msg = error?.message ?: getDefaultErrorMessage(code)
            val iCode = error?.internalCode ?: ""
            val eCode = error?.errorCode ?: code

            val mappedError = mapStatusCodeToError(iCode, msg, eCode)

            BaseResponse.Error(mappedError)
        }
    }
}

private fun getDefaultErrorMessage(status: Int): String {
    return when(status) {
        StatusCodeConstant.BAD_REQUEST_CODE -> "Bad Request"
        StatusCodeConstant.UNAUTHORIZED_CODE -> "Unauthorized"
        StatusCodeConstant.FORBIDDEN_CODE -> "Forbidden"
        StatusCodeConstant.NOT_FOUND_CODE -> "Not Found"
        StatusCodeConstant.INTERNAL_SERVER_ERROR_CODE -> "Internal Server Error"
        StatusCodeConstant.BAD_GATEWAY_CODE -> "Bad Gateway"
        StatusCodeConstant.SERVICE_UNAVAILABLE_CODE -> "Service Unavailable"
        StatusCodeConstant.GATEWAY_TIMEOUT_CODE -> "Gateway Timeout"
        else -> "Unknown Error"
    }
}

private fun mapStatusCodeToError(internalCode: String, message: String, errorCode: Int): BaseError {
    return when (errorCode) {
        StatusCodeConstant.BAD_REQUEST_CODE -> BaseError.BadRequestError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.UNAUTHORIZED_CODE -> BaseError.UnauthorizedError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.FORBIDDEN_CODE -> BaseError.ForbiddenError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.NOT_FOUND_CODE -> BaseError.NotFoundError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.INTERNAL_SERVER_ERROR_CODE -> BaseError.InternalServerError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.BAD_GATEWAY_CODE -> BaseError.BadGatewayError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.SERVICE_UNAVAILABLE_CODE -> BaseError.ServiceUnavailableError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        StatusCodeConstant.GATEWAY_TIMEOUT_CODE -> BaseError.GatewayTimeoutError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )

        else -> BaseError.UndefinedError(
            internalCode = internalCode,
            message = message,
            errorCode = errorCode
        )
    }
}
