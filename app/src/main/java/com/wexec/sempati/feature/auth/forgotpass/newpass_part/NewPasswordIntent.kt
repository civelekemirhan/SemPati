package com.wexec.sempati.feature.auth.forgotpass.newpass_part

sealed class NewPasswordIntent {
    data class PasswordChanged(val password: String) : NewPasswordIntent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : NewPasswordIntent()
    data class Submit(val resetToken: String?) : NewPasswordIntent()
}