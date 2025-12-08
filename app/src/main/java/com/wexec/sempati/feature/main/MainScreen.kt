package com.wexec.sempati.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wexec.sempati.navigation.util.AddPostRoute
import com.wexec.sempati.navigation.util.AppRoute
import com.wexec.sempati.navigation.util.ChatRoute
import com.wexec.sempati.navigation.util.DiscoveryRoute
import com.wexec.sempati.navigation.util.MapRoute
import com.wexec.sempati.navigation.util.ProfileRoute

data class BottomNavItem(
    val title: String,
    val route: AppRoute,
    val icon: ImageVector
)


@Composable
fun MainScreen(mainNavController: NavHostController) {
    val bottomNavController = rememberNavController()

    val navigateToTab: (AppRoute) -> Unit = { route ->
        bottomNavController.navigate(route) {
            popUpTo(bottomNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val leftItems = listOf(
        BottomNavItem("Keşfet", DiscoveryRoute, Icons.Default.Home),
        BottomNavItem("Harita", MapRoute, Icons.Default.LocationOn),
    )

    val rightItems = listOf(
        BottomNavItem("Sohbet", ChatRoute, Icons.Default.Send),
        BottomNavItem("Profil", ProfileRoute, Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            CustomBottomNavigation(
                leftItems = leftItems,
                rightItems = rightItems,
                bottomNavController = bottomNavController,
                onCenterButtonClick = { navigateToTab(AddPostRoute) },
                navigateToTab = navigateToTab
            )
        }
    ) { innerPadding ->
        MainInsideNavGraph(
            innerPadding = innerPadding,
            mainNavController = mainNavController,
            navController = bottomNavController
        )
    }
}

@Composable
fun CustomBottomNavigation(
    leftItems: List<BottomNavItem>,
    rightItems: List<BottomNavItem>,
    bottomNavController: androidx.navigation.NavHostController,
    onCenterButtonClick: () -> Unit,
    navigateToTab: (AppRoute) -> Unit
) {
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Bottom Navigation Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(80.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sol taraf butonları
                leftItems.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.hasRoute(item.route::class)
                    } == true

                    BottomNavItemButton(
                        item = item,
                        isSelected = isSelected,
                        onClick = { navigateToTab(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                rightItems.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.hasRoute(item.route::class)
                    } == true

                    BottomNavItemButton(
                        item = item,
                        isSelected = isSelected,
                        onClick = { navigateToTab(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = onCenterButtonClick,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(64.dp)
                    .offset(y = (-40).dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ekle",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun BottomNavItemButton(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
            )
        }
    }
}