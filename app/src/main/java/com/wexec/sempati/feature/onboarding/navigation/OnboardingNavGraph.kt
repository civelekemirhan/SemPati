package com.wexec.sempati.feature.onboarding.navigation


import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.onboarding.OnboardingScreen
import com.wexec.sempati.navigation.util.AppRoute

fun NavController.navigateToOnboardingScreen(navOptions: NavOptions? = null) {
    navigate(AppRoute.OnboardingRoute, navOptions)
}

fun NavGraphBuilder.onBoardingScreen(
    onNavigate: () -> Unit,
) {
    composable<AppRoute.OnboardingRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        OnboardingScreen(onNavigate = {
            onNavigate()
        })
    }
}
