package com.wexec.sempati.feature.auth.login

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState.Loading
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: AuthRepository,
    private val dataStoreManager: DataStoreManager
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
                    val response = loginRepository.login(
                        username = uiDataState.value.userMail,
                        password = uiDataState.value.password
                    )
                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(Success(response.data, "Login Success"))
                            if (uiDataState.value.rememberMe) {
                                dataStoreManager.saveTokens(
                                    response.data.accessToken,
                                    response.data.refreshToken
                                )
                            }
                        }
                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }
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