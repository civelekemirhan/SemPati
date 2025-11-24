package com.wexec.sempati.feature.auth.login

data class LoginDataState (
    val userMail: String = "",
    val password: String = "",
    val rememberMe: Boolean = false
)