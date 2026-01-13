package com.wexec.sempati.feature.main

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wexec.sempati.R
import com.wexec.sempati.core.common.LocalGlobalUiViewModel
import com.wexec.sempati.feature.main.chat.chat_recent.ChatRecentViewModel
import com.wexec.sempati.navigation.util.*
import kotlinx.coroutines.delay

data class BottomNavItem(
    val title: String,
    val route: AppRoute,
    val iconRes: Int? = null,
    val iconVector: ImageVector? = null,
    val isFab: Boolean = false
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(mainNavController: NavHostController) {

    val globalViewModel = LocalGlobalUiViewModel.current
    val chatRecentViewModel: ChatRecentViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        globalViewModel.connectSocket()
    }

    val pendingDeepLink by globalViewModel.pendingChatDeepLink.collectAsStateWithLifecycle()

    LaunchedEffect(pendingDeepLink) {
        pendingDeepLink?.let { route ->
            delay(100)
            mainNavController.navigate(route)
            globalViewModel.clearPendingDeepLink()
        }
    }

    val pendingProfileDeepLink by globalViewModel.pendingProfileDeepLink.collectAsStateWithLifecycle()
    LaunchedEffect(pendingProfileDeepLink) {
        pendingProfileDeepLink?.let { route ->
            delay(100)
            mainNavController.navigate(route)
            globalViewModel.clearPendingProfileDeepLink()
        }
    }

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

    val navItems = listOf(
        BottomNavItem("Keşfet", DiscoveryRoute, iconRes = R.drawable.discovery_icon),
        BottomNavItem("Harita", MapRoute, iconRes = R.drawable.map_icon),
        BottomNavItem("Paylaşım", AddPostRoute, iconRes = R.drawable.add_btn_ic, isFab = true),
        BottomNavItem("Sohbet", ChatRecentRoute, iconVector = Icons.AutoMirrored.Filled.Send),
        BottomNavItem("Profil", ProfileRoute, iconRes = R.drawable.profile_icon)
    )

    Scaffold(
        bottomBar = {
            CustomBottomNavigation(
                items = navItems,
                bottomNavController = bottomNavController,
                onCenterButtonClick = { navigateToTab(AddPostRoute) },
                navigateToTab = navigateToTab
            )
        }
    ) { innerPadding ->
        MainInsideNavGraph(
            innerPadding = innerPadding,
            mainNavController = mainNavController,
            navController = bottomNavController,
            chatRecentViewModel = chatRecentViewModel
        )
    }
}

@Composable
fun CustomBottomNavigation(
    items: List<BottomNavItem>,
    bottomNavController: NavHostController,
    onCenterButtonClick: () -> Unit,
    navigateToTab: (AppRoute) -> Unit
) {
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Surface(
        color = Color.White,
        shadowElevation = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(70.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                if (item.isFab) onCenterButtonClick()
                                else navigateToTab(item.route)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.isFab) {
                        if (item.iconRes != null) {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = "Ekle",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(56.dp)
                            )
                        } else if (item.iconVector != null) {
                            Icon(
                                imageVector = item.iconVector,
                                contentDescription = "Ekle",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    } else {
                        // --- NORMAL BUTONLAR ---
                        val isSelected = currentDestination?.hierarchy?.any {
                            it.hasRoute(item.route::class)
                        } == true

                        val iconColor = if (isSelected) Color.Black else Color.Gray

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (item.iconRes != null) {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = item.title,
                                    tint = iconColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else if (item.iconVector != null) {
                                Icon(
                                    imageVector = item.iconVector,
                                    contentDescription = item.title,
                                    tint = iconColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            if (item.title.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = iconColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}