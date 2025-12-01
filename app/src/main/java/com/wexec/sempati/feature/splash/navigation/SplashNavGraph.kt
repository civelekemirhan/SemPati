package com.wexec.sempati.feature.splash.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.splash.SplashScreen
import com.wexec.sempati.navigation.util.SplashRoute

fun NavGraphBuilder.splashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
) {
    composable<SplashRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        SplashScreen(
            onNavigateToOnboarding = onNavigateToOnboarding,
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToMain = onNavigateToMain
        )
    }
}