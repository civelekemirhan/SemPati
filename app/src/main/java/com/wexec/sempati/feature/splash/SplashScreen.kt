package com.wexec.sempati.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.R
import com.wexec.sempati.ui.theme.dimensions
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    var isMinDelayPassed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(2000)
        isMinDelayPassed = true
    }

    LaunchedEffect(isMinDelayPassed, destination) {
        if (isMinDelayPassed) {
            when (destination) {
                SplashDestination.Loading -> {

                }

                SplashDestination.Onboarding -> onNavigateToOnboarding()
                SplashDestination.Login -> onNavigateToLogin()
                SplashDestination.Main -> onNavigateToMain()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFED795))
            .padding(MaterialTheme.dimensions.paddingLarge),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.sempatilogo),
                contentDescription = "Sempati Logo",
                modifier = Modifier.size(MaterialTheme.dimensions.iconSize * 6)
            )

            Text(
                modifier = Modifier.offset(y = -(MaterialTheme.dimensions.paddingLarge)),
                text = "Çok Amaçlı Hayvansever Ağı",
                fontSize = MaterialTheme.dimensions.fontSizeSmall,
                color = Color(0xFF873C0D)
            )
        }
    }
}