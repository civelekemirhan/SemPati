package com.wexec.sempati.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.Outcome
import com.wexec.sempati.core.common.data.BaseError
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(private val registerRepository: AuthRepository) :
    CoreViewModel<RegisterDataState, RegisterIntent>(
        initialState = RegisterDataState()
    ) {

    override suspend fun handleIntent(intent: RegisterIntent) {
        when (intent) {
            RegisterIntent.Register -> {
                updateOutcome(Outcome.Loading)
                val response = registerRepository.register(
                    username = uiDataState.value.username,
                    password = uiDataState.value.password,
                    confirmPassword = uiDataState.value.confirmPassword,
                    email = uiDataState.value.email
                )
                when (response) {
                    is BaseResponse.Success -> {
                        updateOutcome(Outcome.Success(response.data, "Register Success"))
                    }
                    is BaseResponse.Error -> {
                        errorHandling(response.error)
                    }
                }
            }

            is RegisterIntent.SetUsername -> {
                updateState {
                    copy(username = intent.username)
                }
            }
            is RegisterIntent.setConfirmPassword -> {
                updateState {
                    copy(confirmPassword = intent.confirmPassword)
                }
            }
            is RegisterIntent.setEmail -> {
                updateState {
                    copy(email = intent.email)
                }
            }
            is RegisterIntent.setPassword -> {
                updateState {
                    copy(password = intent.password)
                }
            }
        }
    }

}