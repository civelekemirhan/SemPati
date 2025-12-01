package com.wexec.sempati.feature.auth.forgotpass.mail_part

sealed class ForgotPasswordIntent {

    data class MailChanged(val mail: String) : ForgotPasswordIntent()

    object Submit : ForgotPasswordIntent()

}