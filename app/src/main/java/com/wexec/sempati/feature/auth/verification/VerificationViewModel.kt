package com.wexec.sempati.feature.auth.verification

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(private val authRepository: AuthRepository) :
    CoreViewModel<VerificationDataState, VerificationIntent>(
        initialState = VerificationDataState()
    ) {
    override suspend fun handleIntent(intent: VerificationIntent) {
        when (intent) {
            is VerificationIntent.VerificationCodeChange -> {
                updateState {
                    copy(verificationCode = intent.code)
                }
            }

            VerificationIntent.Verify -> {
                updateUiState(UiState.Loading)
                viewModelScope.launch {
                    val response = authRepository.verify(uiDataState.value.verificationCode)
                    when (response) {
                        is BaseResponse.Success -> {
                            updateUiState(
                                Success(
                                    response.data,
                                    "Doğrulama Başarılı. Hoş Geldiniz!"
                                )
                            )
                        }

                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }
                }
            }
        }
    }
}