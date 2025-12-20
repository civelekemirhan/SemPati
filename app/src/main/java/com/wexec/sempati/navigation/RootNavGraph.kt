package com.wexec.sempati.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.auth.authNavigation
import com.wexec.sempati.feature.main.MainScreen
import com.wexec.sempati.feature.main.addpet.AddPetScreen
import com.wexec.sempati.feature.main.petstory.PetStoryScreen
import com.wexec.sempati.feature.main.postdetail.PostDetailScreen
import com.wexec.sempati.feature.main.profile.profiledetail.ProfileDetailScreen
import com.wexec.sempati.feature.onboarding.navigation.onBoardingScreen
import com.wexec.sempati.feature.splash.navigation.splashScreen
import com.wexec.sempati.navigation.util.AddPetRoute
import com.wexec.sempati.navigation.util.LoginRoute
import com.wexec.sempati.navigation.util.MainGraph
import com.wexec.sempati.navigation.util.OnboardingRoute
import com.wexec.sempati.navigation.util.PetStoryRoute
import com.wexec.sempati.navigation.util.PostDetailRoute
import com.wexec.sempati.navigation.util.ProfileDetailRoute
import com.wexec.sempati.navigation.util.SplashRoute

@Composable
fun SetupNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
    ) {
        splashScreen(
            onNavigateToOnboarding = {
                navController.navigate(OnboardingRoute) {
                    popUpTo<SplashRoute> { inclusive = true }
                }
            },
            onNavigateToLogin = {
                navController.navigate(LoginRoute) {
                    popUpTo<SplashRoute> { inclusive = true }
                }
            },
            onNavigateToMain = {
                navController.navigate(MainGraph) {
                    popUpTo<SplashRoute> { inclusive = true }
                }
            }
        )

        onBoardingScreen(
            onNavigate = {
                navController.navigate(LoginRoute) {
                    popUpTo<OnboardingRoute> { inclusive = true }
                }
            }
        )

        authNavigation(navController)

        composable<MainGraph> {
            MainScreen(navController)
        }

        composable<AddPetRoute> {
            AddPetScreen(
                onBackClick = { navController.popBackStack() },
            )
        }

        composable<ProfileDetailRoute> { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            ProfileDetailScreen(
                userId = userId,
                onPostClick = { postId ->

                },
                onPetClick = { petId ->

                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<PostDetailRoute> { backStackEntry ->

            val postId = backStackEntry.arguments?.getInt("postId") ?: 0

            PostDetailScreen(
                postId = postId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable<PetStoryRoute> { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId") ?: 0
            PetStoryScreen(
                petId = petId,
                onCloseClick = { navController.popBackStack() }
            )
        }
    }
}