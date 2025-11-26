package com.wexec.sempati.feature.auth.verification

sealed class VerificationIntent {

    data class VerificationCodeChange(val code: String) : VerificationIntent()

    object Verify : VerificationIntent()

}