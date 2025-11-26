package com.wexec.sempati.core.common.data

import kotlinx.serialization.Serializable

@Serializable
sealed class BaseError {
    abstract val message: String
    abstract val internalCode: String
    abstract val errorCode: Int

    @Serializable
    data class UndefinedError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class BadRequestError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class UnauthorizedError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class ForbiddenError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class NotFoundError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class InternalServerError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class BadGatewayError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class ServiceUnavailableError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()

    @Serializable
    data class GatewayTimeoutError(
        override val internalCode: String,
        override val message: String,
        override val errorCode: Int
    ) : BaseError()
}