package com.wexec.sempati.core.common.data

abstract class CoreRepository {
    protected suspend fun <T> safeApiCall(
        call: suspend () -> ApiResponse<T>
    ): BaseResponse<T> {
        return try {
            call().toBaseResponse()
        } catch (e: Exception) {
            BaseResponse.Error(
                BaseError.UndefinedError(
                    message = e.message ?: "Unknown Error",
                    internalCode = "Unknown Error",
                    errorCode = 0
                )
            )
        }
    }
}
