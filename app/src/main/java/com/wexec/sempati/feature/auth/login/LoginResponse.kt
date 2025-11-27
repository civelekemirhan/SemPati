package com.wexec.sempati.feature.auth.login

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
)