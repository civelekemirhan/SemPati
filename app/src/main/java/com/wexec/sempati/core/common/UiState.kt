package com.wexec.sempati.core.common

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success<TYPE>(val data: TYPE?, val message: String?) : UiState()
    data class Error<TYPE>(val code: Int = -1, val message: TYPE?) : UiState()

}