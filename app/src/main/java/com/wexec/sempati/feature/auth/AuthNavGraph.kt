package com.wexec.sempati.feature.auth

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.wexec.sempati.feature.auth.login.LoginScreen
import com.wexec.sempati.feature.auth.register.RegisterScreen
import com.wexec.sempati.feature.auth.verification.VerificationScreen
import com.wexec.sempati.navigation.util.AppRoute

fun NavController.navigateToLoginScreen(navOptions: NavOptions? = null) {
    navigate(AppRoute.LoginRoute, navOptions)
}

fun NavGraphBuilder.authNavigation(
    navController: NavController,
) {
    composable<AppRoute.LoginRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        LoginScreen(
            onLoginClick = {

            },
            onNavigateToRegister = {
                navController.navigate(AppRoute.RegisterRoute)
            },
            onNavigateToForgotPassword = {
                navController.navigate(AppRoute.ForgotPasswordRoute)
            }
        )
    }

    composable<AppRoute.RegisterRoute> {
        RegisterScreen(
            onBack = {
                navController.navigate(AppRoute.LoginRoute) {
                    popUpTo(AppRoute.LoginRoute) {
                        inclusive = true
                    }
                }
            },
            onRegister = { email ->
                navController.navigate(AppRoute.VerificationRoute(email))
            }
        )
    }

    composable<AppRoute.ForgotPasswordRoute> {

    }
    composable<AppRoute.VerificationRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VerificationRoute>()
        VerificationScreen(
            email = route.email,
            onBack = { navController.popBackStack() },
        )
    }

}