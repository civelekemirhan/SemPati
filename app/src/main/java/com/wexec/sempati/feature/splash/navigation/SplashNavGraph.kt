package com.wexec.sempati.feature.splash.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wexec.sempati.feature.splash.SplashScreen
import com.wexec.sempati.navigation.util.NavigationConstant.SPLASH_GRAPH_ROUTE
import com.wexec.sempati.navigation.util.NavigationConstant.SPLASH_SCREEN

fun NavGraphBuilder.splashNavGraph(navController: NavHostController) {

    navigation(
        route = SPLASH_GRAPH_ROUTE,
        startDestination = SPLASH_SCREEN
    ) {

        composable(route = SPLASH_SCREEN){
            SplashScreen {
                navController.navigate(SPLASH_SCREEN) {
                    popUpTo(SPLASH_SCREEN) {
                        inclusive = true
                    }
                }
            }
        }

    }
}
