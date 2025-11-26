package com.wexec.sempati.core.common.data
sealed class BaseError {

    abstract val message: String
    abstract val code: Int

    data class UndefinedError(override val message: String, override val code: Int) : BaseError()

    data class BadRequestError(override val code: Int, override val message: String) : BaseError()

    data class UnauthorizedError(override val code: Int, override val message: String) : BaseError()

    data class ForbiddenError(override val code: Int, override val message: String) : BaseError()

    data class NotFoundError(override val code: Int, override val message: String) : BaseError()

    data class InternalServerError(override val code: Int, override val message: String) :
        BaseError()

    data class BadGatewayError(override val code: Int, override val message: String) : BaseError()

    data class ServiceUnavailableError(override val code: Int, override val message: String) :
        BaseError()

    data class GatewayTimeoutError(override val code: Int, override val message: String) :
        BaseError()


}
