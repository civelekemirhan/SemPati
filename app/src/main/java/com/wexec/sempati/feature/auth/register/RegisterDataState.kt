package com.wexec.sempati.feature.auth.register

data class RegisterDataState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val email: String = "",
    val gender: GenderType = GenderType.PREFER_NOT_SAY,
)