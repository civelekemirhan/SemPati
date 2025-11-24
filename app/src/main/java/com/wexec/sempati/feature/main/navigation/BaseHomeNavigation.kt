package com.wexec.sempati.feature.main.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.main.MainScreenWithBottomNav
import com.wexec.sempati.navigation.util.AppRoute

fun NavGraphBuilder.mainNavigation(navController: NavController) {

    composable<AppRoute.DiscoveryRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        MainScreenWithBottomNav(navController = navController)
    }

    composable<AppRoute.MapRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        MainScreenWithBottomNav(navController = navController)
    }

    composable<AppRoute.AddPostRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        MainScreenWithBottomNav(navController = navController)
    }

    composable<AppRoute.ChatRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        MainScreenWithBottomNav(navController = navController)
    }

    composable<AppRoute.ProfileRoute>(
        enterTransition = { fadeIn(animationSpec = tween(1000)) },
        exitTransition = { fadeOut(animationSpec = tween(1000)) },
    ) {
        MainScreenWithBottomNav(navController = navController)
    }

//    composable<AppRoute.ProductDetailRoute> { backStackEntry ->
//        val args = backStackEntry.toRoute<AppRoute.ProductDetailRoute>()
//        ProductDetailScreen(
//            productId = args.productId,
//            onNavigateBack = { navController.navigateUp() }
//        )
//    }
//
//    composable<AppRoute.UserDetailRoute> { backStackEntry ->
//        val args = backStackEntry.toRoute<AppRoute.UserDetailRoute>()
//        UserDetailScreen(
//            userId = args.userId,
//            onNavigateBack = { navController.navigateUp() }
//        )
//    }
}