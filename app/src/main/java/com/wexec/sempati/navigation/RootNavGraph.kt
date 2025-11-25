package com.wexec.sempati.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import com.wexec.sempati.feature.auth.authNavigation
import com.wexec.sempati.feature.auth.navigateToLoginScreen
import com.wexec.sempati.feature.onboarding.navigateToOnboarding
import com.wexec.sempati.feature.onboarding.onboardingNavGraph
import com.wexec.sempati.feature.splash.navigation.splashScreen

@Composable
fun SetupNavGraph(navController: NavHostController, isOnboardingCompleted: Boolean = false) {
    NavHost(
        navController = navController,
        startDestination = "splash",  // Direkt string
    ) {
        splashScreen(onNavigate = {
            if (isOnboardingCompleted) {
                navController.navigateToLoginScreen(
                    navOptions = NavOptions.Builder()
                        .setPopUpTo("splash", inclusive = true)
                        .build()
                )
            } else {
                navController.navigateToOnboarding(
                    navOptions = NavOptions.Builder()
                        .setPopUpTo("splash", inclusive = true)
                        .build()
                )
            }
        })

        onboardingNavGraph(onNavigateToLogin = {
            navController.navigateToLoginScreen(
                navOptions = NavOptions.Builder()
                    .setPopUpTo("onboarding", inclusive = true)
                    .build()
            )
        })

        authNavigation(navController)
    }
}
