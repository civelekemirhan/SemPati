package com.wexec.sempati.feature.auth.register

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState.Loading
import com.wexec.sempati.core.common.UiState.Success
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
                viewModelScope.launch {
                    updateUiState(Loading)
                    val response = registerRepository.register(
                        username = uiDataState.value.username,
                        password = uiDataState.value.password,
                        confirmPassword = uiDataState.value.confirmPassword,
                        email = uiDataState.value.email,
                        phoneNumber = uiDataState.value.phoneNumber
                    )
                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(Success(response.data, response.data))
                        }

                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }
                }
            }

            is RegisterIntent.SetUsername -> {
                updateState {
                    copy(username = intent.username)
                }
            }
            is RegisterIntent.SetConfirmPassword -> {
                updateState {
                    copy(confirmPassword = intent.confirmPassword)
                }
            }

            is RegisterIntent.SetEmail -> {
                updateState {
                    copy(email = intent.email)
                }
            }

            is RegisterIntent.SetPassword -> {
                updateState {
                    copy(password = intent.password)
                }
            }

            is RegisterIntent.SetPhoneNumber -> {
                updateState {
                    copy(phoneNumber = intent.phoneNumber)
                }
            }
        }
    }

}