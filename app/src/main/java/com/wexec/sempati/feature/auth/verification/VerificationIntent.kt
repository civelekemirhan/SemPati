package com.wexec.sempati.feature.auth.verification

sealed class VerificationIntent {

    data class VerificationCodeChange(val code: String) : VerificationIntent()
    data class Verify(val email: String?, val isPasswordReset: Boolean?) : VerificationIntent()

    data class Resend(
        val email: String?,
        val phoneNum: String?,
        val username: String?,
        val password: String?,
        val confirmPassword: String?,
        val isPasswordReset: Boolean?
    ) : VerificationIntent()
}