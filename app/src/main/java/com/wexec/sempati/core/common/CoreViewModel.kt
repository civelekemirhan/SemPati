package com.wexec.sempati.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.data.BaseError
import com.wexec.sempati.core.common.data.InternalCodeConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
abstract class CoreViewModel<STATE, INTENT>(
    initialState: STATE
) : ViewModel() {

    private val _uiDataState = MutableStateFlow(initialState)
    val uiDataState: StateFlow<STATE> = _uiDataState.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    protected fun updateState(update: STATE.() -> STATE) {
        viewModelScope.launch {
            _uiDataState.value = _uiDataState.value.update()
        }
    }

    protected suspend fun updateUiState(uiState: UiState) {
        viewModelScope.launch {
            _uiState.value = uiState
        }
    }

    fun onIntent(intent: INTENT) {
        viewModelScope.launch {
            handleIntent(intent)
        }
    }


    suspend fun errorHandling(error: BaseError) {
        val uiState = when (error) {
            is BaseError.UndefinedError -> UiState.Error(message = error.message)
            else -> UiState.Error(code = error.status ?: -1, message = error.message)
        }
        updateUiState(uiState)
    }

    fun resetUiState() {
        viewModelScope.launch {
            _uiState.value = UiState.Idle
        }
    }

    fun resetUiDataState(initialState: STATE) {
        viewModelScope.launch {
            _uiDataState.value = initialState
        }
    }

    protected abstract suspend fun handleIntent(intent: INTENT)
}
