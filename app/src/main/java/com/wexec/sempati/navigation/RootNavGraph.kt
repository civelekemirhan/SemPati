package com.wexec.sempati.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.wexec.sempati.feature.onboarding.navigation.onboardingNavGraph
import com.wexec.sempati.feature.splash.navigation.splashNavGraph
import com.wexec.sempati.navigation.util.NavigationConstant.ROOT_GRAPH_ROUTE
import com.wexec.sempati.navigation.util.NavigationConstant.SPLASH_GRAPH_ROUTE

@Composable
fun SetupNavGraph(navController: NavHostController){

    NavHost(
        navController = navController,
        startDestination = SPLASH_GRAPH_ROUTE,
        route = ROOT_GRAPH_ROUTE
    ){
        splashNavGraph(navController)
        onboardingNavGraph(navController)

    }

}