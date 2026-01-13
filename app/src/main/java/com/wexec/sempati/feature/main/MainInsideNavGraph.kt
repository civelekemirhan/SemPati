package com.wexec.sempati.feature.main

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.main.discovery.DiscoveryScreen
import com.wexec.sempati.feature.main.profile.ProfileScreen
import com.wexec.sempati.navigation.util.AddPetRoute
import com.wexec.sempati.navigation.util.AddPostRoute
import com.wexec.sempati.navigation.util.DiscoveryRoute
import com.wexec.sempati.navigation.util.LoginRoute
import com.wexec.sempati.navigation.util.MainGraph
import com.wexec.sempati.navigation.util.MapRoute
import com.wexec.sempati.navigation.util.ProfileRoute
import com.wexec.sempati.feature.main.addpost.AddPostScreen // 🚨 BU SATIRI EKLEYİN
import com.wexec.sempati.feature.main.chat.chat_recent.ChatRecentScreen
import com.wexec.sempati.feature.main.chat.chat_recent.ChatRecentViewModel
import com.wexec.sempati.feature.main.map.MapScreen
import com.wexec.sempati.navigation.util.ChatDetailRoute
import com.wexec.sempati.navigation.util.ChatRecentRoute
import com.wexec.sempati.navigation.util.PetStoryRoute
import com.wexec.sempati.navigation.util.PostDetailRoute
import com.wexec.sempati.navigation.util.ProfileDetailRoute
import com.wexec.sempati.navigation.util.ReelsScreenRoute

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainInsideNavGraph(
    navController: NavHostController,
    mainNavController: NavHostController,
    innerPadding: PaddingValues,
    chatRecentViewModel: ChatRecentViewModel
) {
    NavHost(
        navController = navController,
        startDestination = DiscoveryRoute,
        modifier = Modifier.padding(innerPadding)
    ) {
        composable<DiscoveryRoute> {
            DiscoveryScreen(
                onProfileNameClick = { userId ->
                    mainNavController.navigate(
                        ProfileDetailRoute(userId)
                    )
                },
                onDmClick = { recipientId, recipientName, recipientAvatar ->
                    mainNavController.navigate(
                        ChatDetailRoute(
                            recipientId,
                            recipientName,
                            recipientAvatar
                        )
                    )
                },
                onReelsClick = {
                    mainNavController.navigate(
                        ReelsScreenRoute
                    )
                },
                onPetClick = {
                    mainNavController.navigate(PetStoryRoute(it.toInt()))
                },
                onCommentProfileClick = {
                    mainNavController.navigate(ProfileDetailRoute(it))
                }
            )
        }
        composable<MapRoute> {
            MapScreen(
                onContact = { recipientId, recipientName, recipientIcon ->
                    mainNavController.navigate(
                        ChatDetailRoute(
                            recipientId, recipientName, recipientIcon
                        )
                    )
                },
                onClickUserName = { userId ->
                    mainNavController.navigate(ProfileDetailRoute(userId))
                }
            )
        }
        composable<AddPostRoute> {
            AddPostScreen(navController = navController)
        }
        composable<ChatRecentRoute> {
            ChatRecentScreen(
                viewModel = chatRecentViewModel,
                onChatClick = { recipientId, recipientName, recipientAvatar ->
                    mainNavController.navigate(
                        ChatDetailRoute(
                            recipientId,
                            recipientName,
                            recipientAvatar ?: "ICON"
                        )
                    )
                }
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onLogoutClick = {
                    mainNavController.navigate(LoginRoute) {
                        popUpTo(MainGraph) { inclusive = true }
                    }
                },
                onPostClick = { id ->
                    mainNavController.navigate(PostDetailRoute(id?.toInt()?:0))
                },
                onPetClick = {
                    mainNavController.navigate(PetStoryRoute(it.toInt()))
                },
                onAddPet = {
                    mainNavController.navigate(AddPetRoute)
                }
            )
        }
    }
}