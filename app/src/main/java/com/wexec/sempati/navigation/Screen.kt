package com.wexec.sempati.navigation

import com.wexec.sempati.navigation.util.NavigationConstant.HOME_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.LOGIN_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.ONBOARDING_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.PROFILE_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.REGISTER_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.SETTINGS_SCREEN
import com.wexec.sempati.navigation.util.NavigationConstant.SPLASH_SCREEN

sealed class Screen(val route: String) {

    data object Splash : Screen(SPLASH_SCREEN)
    data object Onboarding : Screen(ONBOARDING_SCREEN)

    data object Login : Screen(LOGIN_SCREEN)
    data object Register : Screen(REGISTER_SCREEN)
    data object Home : Screen(HOME_SCREEN)
    data object Profile : Screen(PROFILE_SCREEN)
    data object Settings : Screen(SETTINGS_SCREEN)



}