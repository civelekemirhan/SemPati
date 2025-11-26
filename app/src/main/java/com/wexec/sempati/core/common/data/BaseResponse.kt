package com.wexec.sempati.core.common.data
sealed class BaseResponse<out T> {
    data class Success<T>(val data: T) : BaseResponse<T>()
    data class Error<T>(val error: BaseError) : BaseResponse<T>()
}

fun <T> ApiResponse<T>.toBaseResponse(): BaseResponse<T> {
    return when {
        status == StatusCodeConstant.SUCCESS_CODE && payload != null -> {
            BaseResponse.Success(payload)
        }
        status == StatusCodeConstant.SUCCESS_CODE && payload == null -> {
            BaseResponse.Error(BaseError.UndefinedError("Payload is null", status))
        }
        else -> {
            val errorMessage = error?.message ?: getDefaultErrorMessage(error?.code ?: -1)
            BaseResponse.Error(mapStatusCodeToError(error?.code ?: -1, errorMessage))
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

private fun mapStatusCodeToError(status: Int, message: String): BaseError {
    return when(status) {
        StatusCodeConstant.BAD_REQUEST_CODE -> BaseError.BadRequestError(status, message)
        StatusCodeConstant.UNAUTHORIZED_CODE -> BaseError.UnauthorizedError(status, message)
        StatusCodeConstant.FORBIDDEN_CODE -> BaseError.ForbiddenError(status, message)
        StatusCodeConstant.NOT_FOUND_CODE -> BaseError.NotFoundError(status, message)
        StatusCodeConstant.INTERNAL_SERVER_ERROR_CODE -> BaseError.InternalServerError(status, message)
        StatusCodeConstant.BAD_GATEWAY_CODE -> BaseError.BadGatewayError(status, message)
        StatusCodeConstant.SERVICE_UNAVAILABLE_CODE -> BaseError.ServiceUnavailableError(status, message)
        StatusCodeConstant.GATEWAY_TIMEOUT_CODE -> BaseError.GatewayTimeoutError(status, message)
        else -> BaseError.UndefinedError(message, status)
    }
}
