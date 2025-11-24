package com.wexec.sempati.feature.auth.register

sealed class RegisterIntent {
    data class SetUsername(val username: String) : RegisterIntent()
    data class SetPassword(val password: String) : RegisterIntent()
    data class SetConfirmPassword(val confirmPassword: String) : RegisterIntent()
    data class SetEmail(val email: String) : RegisterIntent()

    data class SetPhoneNumber(val phoneNumber: String) : RegisterIntent()
    object Register : RegisterIntent()
}