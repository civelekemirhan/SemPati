package com.wexec.sempati.feature.auth.login

sealed class LoginIntent {
    data class UsernameChanged(val username: String) : LoginIntent()
    data class PasswordChanged(val password: String) : LoginIntent()

    object Login : LoginIntent()

}