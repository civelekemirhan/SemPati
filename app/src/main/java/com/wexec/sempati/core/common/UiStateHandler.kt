package com.wexec.sempati.core.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun UiStateHandler(
    viewModel: CoreViewModel<*, *>,
    uiState: UiState,
    onSuccess: (UiState) -> Unit,
    onLoading: () -> Unit = {},
    onError: (UiState) -> Unit,
    onIdle: () -> Unit = {},
) {
    val globalUiViewModel = LocalGlobalUiViewModel.current

    LaunchedEffect(uiState) {
        when (uiState) {
            is UiState.Error<*> -> {
                globalUiViewModel.hideLoading()
                onError(uiState)
                viewModel.resetUiState()
            }

            UiState.Idle -> {
                onIdle()
                globalUiViewModel.hideLoading()
            }

            UiState.Loading -> {
                onLoading()
                globalUiViewModel.showLoading()
            }

            is UiState.Success<*> -> {
                globalUiViewModel.hideLoading()
                onSuccess(uiState)
                viewModel.resetUiState()
            }
        }
    }
}