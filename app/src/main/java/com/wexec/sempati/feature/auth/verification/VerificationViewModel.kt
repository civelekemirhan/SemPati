package com.wexec.sempati.feature.auth.verification

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState
import com.wexec.sempati.core.common.UiState.Idle
import com.wexec.sempati.core.common.UiState.Loading
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.ForgotPasswordRequest
import com.wexec.sempati.core.common.model.VerifiyResetCodeRequest
import com.wexec.sempati.feature.auth.login.LoginResponse
import com.wexec.sempati.feature.auth.repository.AuthRepository
import com.wexec.sempati.feature.main.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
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
            is VerificationIntent.VerificationCodeChange -> updateState { copy(verificationCode = intent.code) }
            is VerificationIntent.Verify -> verifyCode(
                intent.email,
                isPasswordReset = intent.isPasswordReset ?: false
            )

            is VerificationIntent.Resend -> resendCode(intent, intent.isPasswordReset ?: false)
        }
    }

    private suspend fun verifyCode(email: String?, isPasswordReset: Boolean) {
        updateUiState(Loading)
        if (!isPasswordReset) {
            // Kayıt Doğrulama (Register Verify)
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

                    // --- FCM TOKEN GÜNCELLEME (GÜÇLENDİRİLMİŞ) ---
                    updateFcmToken()

                    fetchUserAndFinish(response.data)

                    updateUiState(Success(response.data, "Doğrulama Başarılı. Hoş Geldiniz!"))
                }

                is BaseResponse.Error -> errorHandling(response.error)
            }
        } else {
            // Şifre Sıfırlama Doğrulama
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

                is BaseResponse.Error -> errorHandling(response.error)
            }
        }
    }

    // 🔥 GÜNCELLENMİŞ VE SAĞLAMLAŞTIRILMIŞ TOKEN GÜNCELLEME
    private fun updateFcmToken() {
        viewModelScope.launch {
            try {
                // 1. Önce DataStore'a bak
                var fcmToken = dataStoreManager.getFcmToken.firstOrNull()

                // 2. Eğer DataStore boşsa Firebase'den ZORLA iste
                if (fcmToken.isNullOrEmpty()) {
                    Log.d("VERIFY_FCM", "DataStore boş, Firebase'den token isteniyor...")
                    try {
                        fcmToken = FirebaseMessaging.getInstance().token.await()

                        // Bulunan token'ı hemen DataStore'a kaydet
                        if (!fcmToken.isNullOrEmpty()) {
                            dataStoreManager.saveFcmToken(fcmToken)
                            Log.d("VERIFY_FCM", "Token Firebase'den alındı ve kaydedildi.")
                        }
                    } catch (e: Exception) {
                        Log.e("VERIFY_FCM", "Firebase token alma hatası: ${e.message}")
                    }
                }

                // 3. Token varsa (Eskiden veya şimdi alındıysa) Backend'e gönder
                if (!fcmToken.isNullOrEmpty()) {
                    Log.d("VERIFY_FCM", "Backend senkronizasyonu başlatılıyor...")
                    authRepository.updateFcmToken(fcmToken)
                    Log.d("VERIFY_FCM", "✅ Token başarıyla Backend'e iletildi.")
                } else {
                    Log.e("VERIFY_FCM", "❌ Token bulunamadı, Backend'e gönderilemedi.")
                }

            } catch (e: Exception) {
                // Doğrulama akışını bozmamak için hatayı yutuyoruz ama logluyoruz
                Log.e("VERIFY_FCM", "Genel Hata: ${e.message}")
                e.printStackTrace()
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
                is BaseResponse.Error -> errorHandling(response.error)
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
                is BaseResponse.Error -> errorHandling(response.error)
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        updateState { copy(isTimerExpired = false, timerText = "02:00") }
        timerJob = viewModelScope.launch {
            val totalSeconds = 120
            for (i in totalSeconds downTo 0) {
                val minutes = i / 60
                val seconds = i % 60
                val formattedTime = String.format("%02d:%02d", minutes, seconds)
                updateState { copy(timerText = formattedTime) }
                if (i == 0) updateState { copy(isTimerExpired = true) }
                delay(1000L)
            }
        }
    }

    private fun fetchUserAndFinish(loginData: LoginResponse?) {
        viewModelScope.launch {
            val profileResponse = profileRepository.getMe()
            when (profileResponse) {
                is BaseResponse.Success -> {
                    profileResponse.data.id?.let { userId ->
                        dataStoreManager.setUserId(userId.toInt())
                    }
                    updateUiState(Success(loginData, "Giriş Başarılı"))
                }

                is BaseResponse.Error -> errorHandling(profileResponse.error)
            }
        }
    }
}