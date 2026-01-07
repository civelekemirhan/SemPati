package com.wexec.sempati.feature.auth.login

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.wexec.sempati.core.common.CoreViewModel
import com.wexec.sempati.core.common.UiState.Loading
import com.wexec.sempati.core.common.UiState.Success
import com.wexec.sempati.core.common.data.BaseResponse
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.feature.auth.repository.AuthRepository
import com.wexec.sempati.feature.main.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val dataStoreManager: DataStoreManager
) : CoreViewModel<LoginDataState, LoginIntent>(
    initialState = LoginDataState()
) {

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged -> updateState { copy(userMail = intent.username) }
            is LoginIntent.PasswordChanged -> updateState { copy(password = intent.password) }
            is LoginIntent.RememberMeChanged -> updateState { copy(rememberMe = intent.rememberMe) }

            LoginIntent.Login -> {
                viewModelScope.launch {
                    updateUiState(Loading)

                    // 1. ADIM: Login İsteği
                    val response = loginRepository.login(
                        username = uiDataState.value.userMail,
                        password = uiDataState.value.password
                    )

                    when (response) {
                        is BaseResponse.Success -> {
                            // 2. ADIM: Tokenları Kaydet
                            dataStoreManager.saveTokens(
                                response.data.accessToken,
                                response.data.refreshToken
                            )
                            dataStoreManager.saveRememberMe(uiDataState.value.rememberMe)

                            // 3. ADIM: FCM Token Güncelleme (Gelişmiş Versiyon)
                            updateFcmToken()

                            // 4. ADIM: Kullanıcı Bilgilerini Çek ve Bitir
                            fetchUserAndFinish(response.data)
                        }

                        is BaseResponse.Error -> {
                            errorHandling(response.error)
                        }
                    }
                }
            }
        }
    }

    // 🔥 GÜNCELLENMİŞ FONKSİYON
    private fun updateFcmToken() {
        viewModelScope.launch {
            try {
                // 1. Önce DataStore'a bak
                var fcmToken = dataStoreManager.getFcmToken.firstOrNull()

                // 2. Eğer DataStore boşsa Firebase'den ZORLA iste
                if (fcmToken.isNullOrEmpty()) {
                    Log.d("LOGIN_FCM", "DataStore boş, Firebase'den token isteniyor...")
                    try {
                        fcmToken = FirebaseMessaging.getInstance().token.await()

                        // Bulunan token'ı hemen DataStore'a kaydet (Bir sonraki açılış için)
                        if (!fcmToken.isNullOrEmpty()) {
                            dataStoreManager.saveFcmToken(fcmToken)
                            Log.d("LOGIN_FCM", "Token Firebase'den alındı ve kaydedildi.")
                        }
                    } catch (e: Exception) {
                        Log.e("LOGIN_FCM", "Firebase token alma hatası: ${e.message}")
                    }
                }

                // 3. Token varsa (Eskiden veya şimdi alındıysa) Backend'e gönder
                if (!fcmToken.isNullOrEmpty()) {
                    Log.d("LOGIN_FCM", "Backend senkronizasyonu başlatılıyor...")
                    loginRepository.updateFcmToken(fcmToken)
                    Log.d("LOGIN_FCM", "✅ Token başarıyla Backend'e iletildi.")
                } else {
                    Log.e("LOGIN_FCM", "❌ Token bulunamadı, Backend'e gönderilemedi.")
                }

            } catch (e: Exception) {
                // Login akışını bozmamak için hatayı yutuyoruz ama logluyoruz
                Log.e("LOGIN_FCM", "Genel Hata: ${e.message}")
                e.printStackTrace()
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

                is BaseResponse.Error -> {
                    errorHandling(profileResponse.error)
                }
            }
        }
    }
}