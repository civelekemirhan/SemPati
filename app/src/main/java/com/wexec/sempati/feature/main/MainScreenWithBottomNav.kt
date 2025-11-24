package com.wexec.sempati.feature.main

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.wexec.sempati.navigation.util.AppRoute

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun MainScreenWithBottomNav(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.hasRoute(item.route::class)
                    } == true

                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                navController.navigate(item.route) {
                                    popUpTo(AppRoute.DiscoveryRoute) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        when {
            currentDestination?.hasRoute<AppRoute.DiscoveryRoute>() == true -> {
//                HomeScreen(
//                    onProductClick = { productId ->
//                        navController.navigate(AppRoute.ProductDetailRoute(productId))
//                    },
//                    modifier = Modifier.padding(paddingValues)
//                )
            }

            currentDestination?.hasRoute<AppRoute.MapRoute>() == true -> {
//                SearchScreen(
//                    onProductClick = { productId ->
//                        navController.navigate(AppRoute.ProductDetailRoute(productId))
//                    },
//                    modifier = Modifier.padding(paddingValues)
//                )
            }

            currentDestination?.hasRoute<AppRoute.AddPostRoute>() == true -> {
//                FavoritesScreen(
//                    onProductClick = { productId ->
//                        navController.navigate(AppRoute.ProductDetailRoute(productId))
//                    },
//                    modifier = Modifier.padding(paddingValues)
//                )
            }

            currentDestination?.hasRoute<AppRoute.ChatRoute>() == true -> {
//                ProfileScreen(
//                    onNavigateToSettings = {
//                        navController.navigate(AppRoute.SettingsRoute)
//                    },
//                    modifier = Modifier.padding(paddingValues)
//                )
            }

            currentDestination?.hasRoute<AppRoute.ProfileRoute>() == true -> {
//                SettingsScreen(
//                    onNavigateBack = { navController.navigateUp() },
//                    modifier = Modifier.padding(paddingValues)
//                )
            }
        }
    }
}

private val bottomNavItems = listOf(
    BottomNavItem("Ana Sayfa", Icons.Default.Home, AppRoute.DiscoveryRoute),
    BottomNavItem("Ara", Icons.Default.Search, AppRoute.MapRoute),
    BottomNavItem("Favoriler", Icons.Default.Favorite, AppRoute.AddPostRoute),
    BottomNavItem("Profil", Icons.Default.Person, AppRoute.ChatRoute),
    BottomNavItem("Ayarlar", Icons.Default.Settings, AppRoute.ProfileRoute)
)

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: AppRoute
)