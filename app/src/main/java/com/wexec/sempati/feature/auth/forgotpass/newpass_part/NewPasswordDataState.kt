package com.wexec.sempati.feature.auth.forgotpass.newpass_part

data class NewPasswordDataState(
    val password: String = "",
    val confirmPassword: String = ""
)