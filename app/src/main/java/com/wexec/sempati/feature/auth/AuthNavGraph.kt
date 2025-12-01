package com.wexec.sempati.feature.auth

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.wexec.sempati.feature.auth.forgotpass.mail_part.ForgotPasswordScreen
import com.wexec.sempati.feature.auth.forgotpass.newpass_part.NewPasswordScreen
import com.wexec.sempati.feature.auth.login.LoginScreen
import com.wexec.sempati.feature.auth.register.RegisterScreen
import com.wexec.sempati.feature.auth.verification.VerificationScreen
import com.wexec.sempati.navigation.util.ForgotPasswordRoute
import com.wexec.sempati.navigation.util.LoginRoute
import com.wexec.sempati.navigation.util.MainGraph
import com.wexec.sempati.navigation.util.NewPasswordRoute
import com.wexec.sempati.navigation.util.RegisterRoute
import com.wexec.sempati.navigation.util.VerificationRoute

fun NavController.navigateToLoginScreen(navOptions: NavOptions? = null) {
    navigate(LoginRoute, navOptions)
}

fun NavGraphBuilder.authNavigation(
    navController: NavController,
) {
    composable<LoginRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        LoginScreen(
            onNavigateToMain = {
                navController.navigate(MainGraph) {
                    popUpTo(LoginRoute) { inclusive = true }
                }
            },
            onNavigateToRegister = {
                navController.navigate(RegisterRoute)
            },
            onNavigateToForgotPassword = {
                navController.navigate(ForgotPasswordRoute)
            }
        )
    }

    composable<RegisterRoute> {
        RegisterScreen(
            onBack = {
                navController.navigate(LoginRoute) {
                    popUpTo(LoginRoute) { inclusive = true }
                }
            },
            onRegister = { email, phoneNum, username, password, confirmPassword ->
                navController.navigate(
                    VerificationRoute(
                        email = email,
                        phoneNum = phoneNum,
                        username = username,
                        password = password,
                        confirmPassword = confirmPassword,
                        isPasswordReset = false
                    )
                )
            }
        )
    }

    composable<ForgotPasswordRoute> {
        ForgotPasswordScreen(
            onBack = {
                navController.popBackStack()
            },
            onNavigateToVerification = { email ->
                navController.navigate(
                    VerificationRoute(
                        email = email,
                        phoneNum = null,
                        username = null,
                        password = null,
                        confirmPassword = null,
                        isPasswordReset = true
                    )
                ) {
                    popUpTo(ForgotPasswordRoute) {
                        inclusive = true
                    }
                }
            },
        )
    }

    composable<VerificationRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<VerificationRoute>()
        VerificationScreen(
            email = route.email,
            phoneNum = route.phoneNum,
            username = route.username,
            password = route.password,
            confirmPassword = route.confirmPassword,
            isPasswordReset = route.isPasswordReset,
            onBack = { navController.popBackStack() },
            onNavigateToMain = {
                navController.navigate(MainGraph) {
                    popUpTo(LoginRoute) { inclusive = true }
                }
            },
            onNavigateToNewPassword = { resetToken ->
                navController.navigate(NewPasswordRoute(resetToken)) {
                    popUpTo<VerificationRoute> {
                        inclusive = true
                    }
                }
            }
        )
    }

    composable<NewPasswordRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<NewPasswordRoute>()
        NewPasswordScreen(
            onNavigateToLogin = {
                navController.navigate(LoginRoute) {
                    popUpTo(LoginRoute) { inclusive = true }
                }
            },
            resetToken = route.resetToken
        )
    }
}