package com.wexec.sempati.feature.auth.register

import com.wexec.sempati.navigation.Screen

sealed class RegisterIntent {
    data class SetUsername(val username: String) : RegisterIntent()
    data class setPassword(val password: String) : RegisterIntent()
    data class setConfirmPassword(val confirmPassword: String) : RegisterIntent()
    data class setEmail(val email: String) : RegisterIntent()
    object Register : RegisterIntent()
}