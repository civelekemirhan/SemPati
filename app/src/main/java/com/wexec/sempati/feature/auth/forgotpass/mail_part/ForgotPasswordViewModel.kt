package com.wexec.sempati.feature.auth.forgotpass.mail_part

import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(private val authRepository: AuthRepository) :
    CoreViewModel<ForgotPasswordDataState, ForgotPasswordIntent>(
        initialState = ForgotPasswordDataState()
    ) {
    override suspend fun handleIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.MailChanged -> {
                updateState { copy(email = intent.mail) }
            }

            ForgotPasswordIntent.Submit -> {
                updateUiState(UiState.Loading)
                val response =
                    authRepository.forgotPassword(ForgotPasswordRequest(uiDataState.value.email))
                when (response) {
                    is BaseResponse.Success -> {
                        updateUiState(UiState.Success(response.data, response.data))
                    }

                    is BaseResponse.Error -> {
                        errorHandling(response.error)
                    }
                }
            }
        }

    }
}