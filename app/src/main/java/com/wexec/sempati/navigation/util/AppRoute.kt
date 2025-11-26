package com.wexec.sempati.navigation.util

import kotlinx.serialization.Serializable

sealed interface AppRoute {


    @Serializable
    data object SplashRoute

    @Serializable
    data object OnboardingRoute

    @Serializable
    data object LoginRoute

    @Serializable
    data object RegisterRoute

    @Serializable
    data object ForgotPasswordRoute

    @Serializable
    data class VerificationRoute(val email: String? = null)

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

}