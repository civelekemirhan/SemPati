package com.wexec.sempati.feature.auth

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import com.wexec.sempati.feature.auth.login.LoginScreen
import com.wexec.sempati.feature.auth.register.RegisterScreen

fun NavController.navigateToLoginScreen(navOptions: NavOptions? = null) {
    navigate("login", navOptions) // Direkt string
}

fun NavGraphBuilder.authNavigation(navController: NavController) {

    composable("login",
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) }
    ) {
        LoginScreen(
            onLoginClick = { /* Login işlemi */ },
            onNavigateToRegister = { navController.navigate("register") },
            onNavigateToForgotPassword = { navController.navigate("forgot_password") }
        )
    }

    composable("register") {
        RegisterScreen(
            onBack = { /* Geri */ },
            onRegister = { /* Register */ }
        )
    }

    composable("forgot_password") {
        // Forgot password ekranı
    }

    composable("verification") {
        // Verification ekranı
    }
}
