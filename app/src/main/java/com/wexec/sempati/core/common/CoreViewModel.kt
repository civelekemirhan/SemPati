package com.wexec.sempati.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.data.BaseError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
abstract class CoreViewModel<STATE, INTENT>(
    initialState: STATE
) : ViewModel() {

    private val _uiDataState = MutableStateFlow(initialState)
    val uiDataState: StateFlow<STATE> = _uiDataState.asStateFlow()

    private val _uiOutcome = MutableStateFlow<Outcome>(Outcome.Idle)
    val uiOutcome: StateFlow<Outcome> = _uiOutcome.asStateFlow()

    protected fun updateState(update: STATE.() -> STATE) {
        _uiDataState.value = _uiDataState.value.update()
    }

    protected fun updateOutcome(outcome: Outcome) {
        _uiOutcome.value = outcome
    }

    fun onIntent(intent: INTENT) {
        viewModelScope.launch {
            handleIntent(intent)
        }
    }

    fun errorHandling(error: BaseError) {
        val outcome = when(error) {
            is BaseError.UndefinedError -> Outcome.Error(message = error.message)
            else -> Outcome.Error(code = error.code ?: -1, message = error.message)
        }
        updateOutcome(outcome)
    }

    protected abstract suspend fun handleIntent(intent: INTENT)
}
