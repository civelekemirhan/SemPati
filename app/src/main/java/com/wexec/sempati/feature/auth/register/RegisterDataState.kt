package com.wexec.sempati.feature.auth.register

data class RegisterDataState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val email: String = "",
    val phoneNumber: String = ""
)