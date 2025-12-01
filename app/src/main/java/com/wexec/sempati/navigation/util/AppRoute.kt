package com.wexec.sempati.navigation.util

import kotlinx.serialization.Serializable

sealed interface AppRoute

@Serializable
data object SplashRoute : AppRoute

@Serializable
data object OnboardingRoute : AppRoute

@Serializable
data object LoginRoute : AppRoute

@Serializable
data object RegisterRoute : AppRoute

@Serializable
data object ForgotPasswordRoute : AppRoute

@Serializable
data class VerificationRoute(
    val email: String,
    val phoneNum: String? = null,
    val username: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null,
    val isPasswordReset: Boolean = false
) : AppRoute

@Serializable
data class NewPasswordRoute(
    val resetToken: String
) : AppRoute

@Serializable
data object MainGraph : AppRoute

@Serializable
data object DiscoveryRoute : AppRoute

@Serializable
data object MapRoute : AppRoute

@Serializable
data object AddPostRoute : AppRoute

@Serializable
data object ChatRoute : AppRoute

@Serializable
data object ProfileRoute : AppRoute