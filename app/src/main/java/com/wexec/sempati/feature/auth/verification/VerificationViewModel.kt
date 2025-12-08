package com.wexec.sempati.feature.auth.verification

import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.Idle
import com.wexec.sempati.core.common.UiState.Loading
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.core.common.model.VerifiyResetCodeRequest
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<VerificationDataState, VerificationIntent>(
    initialState = VerificationDataState()
) {

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    override suspend fun handleIntent(intent: VerificationIntent) {
        when (intent) {
            is VerificationIntent.VerificationCodeChange -> {
                updateState { copy(verificationCode = intent.code) }
            }

            is VerificationIntent.Verify -> {
                verifyCode(intent.email, isPasswordReset = intent.isPasswordReset ?: false)
            }

            is VerificationIntent.Resend -> {
                resendCode(intent, intent.isPasswordReset ?: false)
            }
        }
    }

    private suspend fun verifyCode(email: String?, isPasswordReset: Boolean) {
        updateUiState(Loading)
        if (!isPasswordReset) {
            val response = authRepository.verify(
                email ?: "",
                uiDataState.value.verificationCode
            )
            when (response) {
                is BaseResponse.Success -> {
                    timerJob?.cancel()
                    dataStoreManager.saveTokens(
                        response.data.accessToken,
                        response.data.refreshToken
                    )
                    dataStoreManager.saveRememberMe(false)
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
        } else {
            val response = authRepository.verifyResetCode(
                VerifiyResetCodeRequest(
                    email ?: "",
                    uiDataState.value.verificationCode
                )
            )
            when (response) {
                is BaseResponse.Success -> {
                    timerJob?.cancel()
                    updateUiState(
                        Success(
                            response.data.resetToken,
                            "Doğrulama Başarılı. Şifrenizi Yenileyin!"
                        )
                    )
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }

    }

    private suspend fun resendCode(intent: VerificationIntent.Resend, isPasswordReset: Boolean) {
        updateUiState(Loading)
        if (isPasswordReset) {
            if (intent.email == null) {
                updateUiState(UiState.Error(message = "Email boş olamaz."))
                return
            }
            val response = authRepository.forgotPassword(ForgotPasswordRequest(intent.email))
            when (response) {
                is BaseResponse.Success -> {
                    startTimer()
                    updateUiState(Idle)
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        } else {
            if (intent.email == null ||
                intent.confirmPassword == null ||
                intent.password == null ||
                intent.gender == null ||
                intent.username == null
            ) {
                updateUiState(UiState.Error(message = "Tüm Alanları Doldurunuz."))
                return
            }
            val response = authRepository.register(
                username = intent.username,
                password = intent.password,
                confirmPassword = intent.confirmPassword,
                email = intent.email,
                gender = intent.gender
            )

            when (response) {
                is BaseResponse.Success -> {
                    startTimer()
                    updateUiState(Idle)
                }

                is BaseResponse.Error -> {
                    errorHandling(response.error)
                }
            }
        }

    }

    private fun startTimer() {
        timerJob?.cancel()

        updateState {
            copy(
                isTimerExpired = false,
                timerText = "02:00"
            )
        }

        timerJob = viewModelScope.launch {
            val totalSeconds = 120
            for (i in totalSeconds downTo 0) {
                val minutes = i / 60
                val seconds = i % 60
                val formattedTime = String.format("%02d:%02d", minutes, seconds)

                updateState { copy(timerText = formattedTime) }

                if (i == 0) {
                    updateState { copy(isTimerExpired = true) }
                }

                delay(1000L)
            }
        }
    }
}