package com.wexec.sempati.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import com.wexec.sempati.feature.auth.authNavigation
import com.wexec.sempati.feature.auth.navigateToLoginScreen
import com.wexec.sempati.feature.onboarding.navigation.navigateToOnboardingScreen
import com.wexec.sempati.feature.onboarding.navigation.onBoardingScreen
import com.wexec.sempati.feature.splash.navigation.splashScreen
import com.wexec.sempati.navigation.util.AppRoute


@Composable
fun SetupNavGraph(navController: NavHostController, isOnboardingCompleted: Boolean = false) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.SplashRoute,
    ){
        splashScreen(onNavigate = {
            if (isOnboardingCompleted) {
                navController.navigateToLoginScreen(
                    navOptions = NavOptions.Builder()
                        .setPopUpTo(AppRoute.SplashRoute, inclusive = true)
                        .build()
                )
            } else {
                navController.navigateToOnboardingScreen(
                    navOptions = NavOptions.Builder()
                        .setPopUpTo(AppRoute.SplashRoute, inclusive = true)
                        .build()
                )
            }
        })

        onBoardingScreen(
            onNavigate = {
                navController.navigateToLoginScreen(
                    navOptions = NavOptions.Builder()
                        .setPopUpTo(AppRoute.OnboardingRoute, inclusive = true)
                        .build()
                )
            }
        )

        authNavigation(navController)


    }
}
