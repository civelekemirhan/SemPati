package com.wexec.sempati.feature.auth.forgotpass.newpass_part

import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.VerifyResetPassRequest
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NewPasswordViewModel @Inject constructor(private val authRepository: AuthRepository) :
    CoreViewModel<NewPasswordDataState, NewPasswordIntent>(NewPasswordDataState()) {

    override suspend fun handleIntent(intent: NewPasswordIntent) {
        when (intent) {
            is NewPasswordIntent.PasswordChanged -> {
                updateState { copy(password = intent.password) }
            }

            is NewPasswordIntent.ConfirmPasswordChanged -> {
                updateState { copy(confirmPassword = intent.confirmPassword) }
            }

            is NewPasswordIntent.Submit -> {
                if (intent.resetToken == null) {
                    updateUiState(UiState.Error(message = "Token boş olamaz."))
                    return
                }
                if (uiDataState.value.password.isEmpty() || uiDataState.value.confirmPassword.isEmpty()) {
                    updateUiState(UiState.Error(message = "Tüm alanları doldurunuz."))
                    return
                }
                if (uiDataState.value.password == uiDataState.value.confirmPassword) {
                    updateUiState(UiState.Loading)
                    val response = authRepository.resetPassword(
                        VerifyResetPassRequest(intent.resetToken, uiDataState.value.password)
                    )
                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(Success(response.data, response.data))
                        }

                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }

                } else {
                    updateUiState(UiState.Error(message = "Şifreler uyuşmuyor."))
                }
            }
        }
    }
}