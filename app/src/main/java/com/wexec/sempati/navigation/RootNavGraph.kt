package com.wexec.sempati.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.auth.authNavigation
import com.wexec.sempati.feature.main.MainScreen
import com.wexec.sempati.feature.main.addpet.AddPetScreen
import com.wexec.sempati.feature.main.chat.chatdetail.ChatScreen
import com.wexec.sempati.feature.main.discovery.component.reels.ReelsScreen
import com.wexec.sempati.feature.main.petstory.PetStoryScreen
import com.wexec.sempati.feature.main.postdetail.PostDetailScreen
import com.wexec.sempati.feature.main.profile.profiledetail.ProfileDetailScreen
import com.wexec.sempati.feature.onboarding.navigation.onBoardingScreen
import com.wexec.sempati.feature.splash.navigation.splashScreen
import com.wexec.sempati.navigation.util.AddPetRoute
import com.wexec.sempati.navigation.util.ChatDetailRoute
import com.wexec.sempati.navigation.util.LoginRoute
import com.wexec.sempati.navigation.util.MainGraph
import com.wexec.sempati.navigation.util.OnboardingRoute
import com.wexec.sempati.navigation.util.PetStoryRoute
import com.wexec.sempati.navigation.util.PostDetailRoute
import com.wexec.sempati.navigation.util.ProfileDetailRoute
import com.wexec.sempati.navigation.util.ReelsScreenRoute
import com.wexec.sempati.navigation.util.SplashRoute

@RequiresApi(Build.VERSION_CODES.O)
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
                    postId?.let { it ->
                        navController.navigate(
                            PostDetailRoute(
                                it.toInt()
                            )
                        )
                    }
                },
                onPetClick = { petId ->
                    navController.navigate(
                        PetStoryRoute(
                            petId.toInt()
                        )
                    )
                },
                onBackClick = { navController.popBackStack() },
                onNavigateToChat = { recipientName, recipientIcon ->
                    navController.navigate(
                        ChatDetailRoute(
                            recipientId = userId,
                            recipientName = recipientName,
                            recipientIcon = recipientIcon
                        )
                    )
                }
            )
        }

        composable<PostDetailRoute> { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: 0
            PostDetailScreen(
                postId = postId,
                onBackClick = {
                    navController.popBackStack()
                },
                onCommentProfileClick = {
                    navController.navigate(ProfileDetailRoute(it))
                }
            )
        }

        composable<PetStoryRoute> { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId") ?: 0
            PetStoryScreen(
                petId = petId,
                onCloseClick = { navController.popBackStack() },
            )
        }

        composable<ChatDetailRoute> { backStackEntry ->
            val recipientId = backStackEntry.arguments?.getInt("recipientId") ?: 0
            val recipientName = backStackEntry.arguments?.getString("recipientName") ?: ""
            val recipientAvatar = backStackEntry.arguments?.getString("recipientIcon") ?: ""
            ChatScreen(
                recipientId = recipientId,
                recipientName = recipientName,
                recipientAvatar = recipientAvatar,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToProfile = {
                    navController.navigate(ProfileDetailRoute(recipientId))
                }
            )
        }

        composable<ReelsScreenRoute> {
            ReelsScreen(
                onCloseClick = {
                    navController.popBackStack()
                },
                onProfileClick = { userId ->
                    navController.navigate(ProfileDetailRoute(userId))
                },
                onDmClick = { userId, userName, userAvatar ->
                    navController.navigate(
                        ChatDetailRoute(
                            recipientId = userId,
                            recipientName = userName,
                            recipientIcon = userAvatar ?: ""
                        )
                    )
                },
                onPetClick = {
                    navController.navigate(PetStoryRoute(it.toInt()))
                },
                onCommentProfileClick = {
                    navController.navigate(ProfileDetailRoute(it))
                }
            )
        }
    }
}