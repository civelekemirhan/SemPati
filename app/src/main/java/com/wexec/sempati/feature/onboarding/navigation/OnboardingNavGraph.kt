package com.wexec.sempati.feature.onboarding.navigation


import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wexec.sempati.feature.onboarding.OnboardingScreen
import com.wexec.sempati.navigation.util.NavigationConstant.ONBOARDING_GRAPH_ROUTE
import com.wexec.sempati.navigation.util.NavigationConstant.ONBOARDING_SCREEN

fun NavGraphBuilder.onboardingNavGraph(navController: androidx.navigation.NavHostController) {
    navigation(
        startDestination = ONBOARDING_SCREEN,
        route = ONBOARDING_GRAPH_ROUTE
    ) {
        composable(route = ONBOARDING_SCREEN) {
            OnboardingScreen(navController = navController)
        }
    }
}
