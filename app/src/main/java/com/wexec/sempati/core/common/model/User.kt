package com.wexec.sempati.core.common.model

data class User (
    val username: String,
    val password: String,
    val confirmPassword:String="",
    val email: String="",
    val name: String="",
    val role: String="",
    val token: String="",
    val refreshToken: String=""
)