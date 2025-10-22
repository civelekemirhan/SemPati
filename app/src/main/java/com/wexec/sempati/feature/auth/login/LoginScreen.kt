package com.wexec.sempati.feature.auth.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wexec.sempati.core.common.UiState

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    loginViewModel: LoginViewModel = hiltViewModel<LoginViewModel>()
) {

    val uiState = loginViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.value) {
        when (uiState.value) {
            is UiState.Error<*> -> TODO()
            UiState.Idle -> TODO()
            UiState.Loading -> TODO()
            is UiState.Success<*> -> TODO()
        }
    }


}