package com.wexec.sempati.feature.auth.login

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.*
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: AuthRepository
) :
    CoreViewModel<LoginDataState, LoginIntent>(
        initialState = LoginDataState()
    ) {


    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged -> {
                updateState {
                    copy(userMail = intent.username)
                }
            }
            is LoginIntent.PasswordChanged -> {
                updateState {
                    copy(password = intent.password)
                }
            }
            LoginIntent.Login -> {
                viewModelScope.launch {
                    updateUiState(Loading)
                    delay(100)
                    val response = loginRepository.login(
                        username = uiDataState.value.userMail,
                        password = uiDataState.value.password
                    )
                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(Success(response.data, "Login Success"))
                        }

                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }
                    delay(100)
                    updateUiState(Idle)
                }
            }

            is LoginIntent.RememberMeChanged -> {
                updateState {
                    copy(rememberMe = intent.rememberMe)
                }
            }
        }
    }


}