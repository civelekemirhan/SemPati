package com.wexec.sempati.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.wexec.sempati.feature.main.discovery.DiscoveryScreen
import com.wexec.sempati.feature.main.profile.ProfileScreen
import com.wexec.sempati.navigation.util.AddPetRoute
import com.wexec.sempati.navigation.util.AddPostRoute
import com.wexec.sempati.navigation.util.ChatRoute
import com.wexec.sempati.navigation.util.DiscoveryRoute
import com.wexec.sempati.navigation.util.LoginRoute
import com.wexec.sempati.navigation.util.MainGraph
import com.wexec.sempati.navigation.util.MapRoute
import com.wexec.sempati.navigation.util.ProfileRoute
import com.wexec.sempati.navigation.util.SplashRoute

@Composable
fun MainInsideNavGraph(
    navController: NavHostController,
    mainNavController: NavHostController,
    innerPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = DiscoveryRoute,
        modifier = Modifier.padding(innerPadding)
    ) {
        composable<DiscoveryRoute> {
            DiscoveryScreen()
        }
        composable<MapRoute> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Map Ekranı") }
        }
        composable<AddPostRoute> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("AddPost Ekranı") }

        }
        composable<ChatRoute> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Chat Ekranı") }
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onLogoutClick = {
                    mainNavController.navigate(LoginRoute) {
                        popUpTo(MainGraph) { inclusive = true }
                    }
                },
                onAddPet = {
                    mainNavController.navigate(AddPetRoute)
                }
            )
        }
    }
}