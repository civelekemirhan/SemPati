package com.wexec.sempati.feature.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import com.wexec.sempati.core.common.util.JwtUtils
import com.wexec.sempati.feature.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class SplashDestination {
    object Loading : SplashDestination()
    object Onboarding : SplashDestination()
    object Login : SplashDestination()
    object Main : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val apiService: AuthApiService,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination = _destination.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            // 1. Onboarding Kontrolü
            val isOnboardingSeen = dataStoreManager.isOnboardingSeen.firstOrNull() ?: false
            if (!isOnboardingSeen) {
                _destination.value = SplashDestination.Onboarding
                return@launch
            }

            // ----------------------------------------------------------------
            // 🔥 KRİTİK HAMLE: GÜNCELLEME SENARYOSU İÇİN TOKEN KURTARMA
            // ----------------------------------------------------------------
            // DataStore'da token var mı? Yoksa Firebase'den ZORLA al.
            var fcmToken = dataStoreManager.getFcmToken.firstOrNull()

            if (fcmToken.isNullOrEmpty()) {
                Log.d("SPLASH_DEBUG", "DataStore'da FCM Token yok. Firebase'den isteniyor...")
                try {
                    // Firebase'in o anki token'ını manuel çekiyoruz
                    fcmToken = FirebaseMessaging.getInstance().token.await()

                    // Bulduğumuz token'ı hemen DataStore'a zulalayalım
                    if (!fcmToken.isNullOrEmpty()) {
                        Log.d("SPLASH_DEBUG", "Token bulundu ve kaydedildi: $fcmToken")
                        dataStoreManager.saveFcmToken(fcmToken)
                    }
                } catch (e: Exception) {
                    Log.e("SPLASH_DEBUG", "Firebase Token alınamadı: ${e.message}")
                }
            }
            // ----------------------------------------------------------------


            // 2. Verileri Çek
            val isRememberMe = dataStoreManager.getRememberMe.firstOrNull() ?: false
            val accessToken = dataStoreManager.getAccessToken.firstOrNull()
            val refreshToken = dataStoreManager.getRefreshToken.firstOrNull()


            // 3. "Beni Hatırla" KAPALI ise Temizlik
            if (!isRememberMe) {
                Log.d("SPLASH_DEBUG", "Beni Hatırla KAPALI. Temizlik başlıyor...")
                if (!accessToken.isNullOrEmpty()) {
                    try {
                        authRepository.deleteFcmToken()
                        Log.d("SPLASH_DEBUG", "Backend'den FCM Token silindi.")
                    } catch (e: Exception) {
                        Log.e("SPLASH_DEBUG", "Silme hatası: ${e.message}")
                    }
                }
                dataStoreManager.clearAll()
                _destination.value = SplashDestination.Login
                return@launch
            }

            // 4. Token Yoksa -> Login
            if (accessToken.isNullOrEmpty()) {
                _destination.value = SplashDestination.Login
                return@launch
            }

            // 5. Token Süresi Dolmuşsa -> Refresh
            if (JwtUtils.isTokenExpired(accessToken)) {
                Log.d("SPLASH_DEBUG", "Token süresi dolmuş. Yenileme deneniyor...")
                if (!refreshToken.isNullOrEmpty()) {
                    try {
                        val response =
                            apiService.refreshTokenSync(RefreshTokenRequest(refreshToken))
                        if (response.code == 200 && response.payload != null) {

                            dataStoreManager.saveTokens(
                                response.payload.accessToken,
                                response.payload.refreshToken
                            )

                            // Token yenilendi, FCM'i de SYNC et (Elimizdeki fcmToken ile)
                            if (!fcmToken.isNullOrEmpty()) {
                                try {
                                    authRepository.updateFcmToken(fcmToken)
                                } catch (e: Exception) {
                                }
                            }

                            _destination.value = SplashDestination.Main
                        } else {
                            try {
                                authRepository.deleteFcmToken()
                            } catch (e: Exception) {
                            }
                            dataStoreManager.clearAll()
                            _destination.value = SplashDestination.Login
                        }
                    } catch (e: Exception) {
                        dataStoreManager.clearAll()
                        _destination.value = SplashDestination.Login
                    }
                } else {
                    dataStoreManager.clearAll()
                    _destination.value = SplashDestination.Login
                }
            } else {
                // 6. Token Geçerli -> Main
                Log.d("SPLASH_DEBUG", "✅ Token geçerli. Direkt Main'e gidiliyor.")

                // SYNC: Güncelleme sonrası token değişmese bile backend ile eşle
                if (!fcmToken.isNullOrEmpty()) {
                    try {
                        authRepository.updateFcmToken(fcmToken)
                        Log.d("SPLASH_DEBUG", "FCM Token Backend ile senkronize edildi.")
                    } catch (e: Exception) {
                        Log.e("SPLASH_DEBUG", "FCM Sync Hatası: ${e.message}")
                    }
                }

                _destination.value = SplashDestination.Main
            }
        }
    }
}