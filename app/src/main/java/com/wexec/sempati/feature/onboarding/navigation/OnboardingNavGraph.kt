package com.wexec.sempati.feature.onboarding

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavController.navigateToOnboarding(navOptions: androidx.navigation.NavOptions? = null) {
    navigate("onboarding", navOptions)
}

fun NavGraphBuilder.onboardingNavGraph(onNavigateToLogin: () -> Unit) {
    composable(route = "onboarding") {
        OnboardingScreen(onNavigate = onNavigateToLogin)
    }
}
