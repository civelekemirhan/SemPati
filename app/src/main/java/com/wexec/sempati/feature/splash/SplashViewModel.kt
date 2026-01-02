package com.wexec.sempati.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import com.wexec.sempati.core.common.util.JwtUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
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
    private val apiService: AuthApiService
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination = _destination.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            // 1. Onboarding ve Beni Hatırla Kontrolleri

           val isOnboardingSeen =  dataStoreManager.isOnboardingSeen.firstOrNull() ?: false
           if (!isOnboardingSeen) {
                _destination.value = SplashDestination.Onboarding
                return@launch
            }

            val isRememberMe = dataStoreManager.getRememberMe.firstOrNull() ?: false
            if (!isRememberMe) {
                dataStoreManager.clearAll()
                _destination.value = SplashDestination.Login
                return@launch
            }

            // 2. Tokenları Al
            val accessToken = dataStoreManager.getAccessToken.firstOrNull()
            val refreshToken = dataStoreManager.getRefreshToken.firstOrNull()

            if (accessToken.isNullOrEmpty()) {
                android.util.Log.d("SPLASH_DEBUG", "Access token yok. Login'e gidiliyor.")
                _destination.value = SplashDestination.Login
                return@launch
            }

            // 3. Token Kontrolü
            if (JwtUtils.isTokenExpired(accessToken)) {
                android.util.Log.d(
                    "SPLASH_DEBUG",
                    "Token süresi dolmuş veya bozuk. Yenileme deneniyor..."
                )

                if (!refreshToken.isNullOrEmpty()) {
                    try {
                        val response =
                            apiService.refreshTokenSync(RefreshTokenRequest(refreshToken))

                        android.util.Log.d(
                            "SPLASH_DEBUG",
                            "Refresh API Response: code=${response.code}, hasPayload=${response.payload != null}"
                        )

                        // ✅ DÜZELTME: 0 değil, 200 olmalı!
                        if (response.code == 200 && response.payload != null) {
                            android.util.Log.d(
                                "SPLASH_DEBUG",
                                "✅ Yenileme BAŞARILI. Main'e gidiliyor."
                            )

                            dataStoreManager.saveTokens(
                                response.payload.accessToken,
                                response.payload.refreshToken
                            )
                            _destination.value = SplashDestination.Main
                        } else {
                            android.util.Log.e(
                                "SPLASH_DEBUG",
                                "❌ Yenileme BAŞARISIZ (code=${response.code}). Login'e gidiliyor."
                            )
                            dataStoreManager.clearAll()
                            _destination.value = SplashDestination.Login
                        }
                    } catch (e: Exception) {
                        android.util.Log.e(
                            "SPLASH_DEBUG",
                            "❌ Yenileme sırasında Exception: ${e.message}",
                            e
                        )
                        dataStoreManager.clearAll()
                        _destination.value = SplashDestination.Login
                    }
                } else {
                    android.util.Log.e("SPLASH_DEBUG", "Refresh Token yok. Login'e gidiliyor.")
                    dataStoreManager.clearAll()
                    _destination.value = SplashDestination.Login
                }
            } else {
                android.util.Log.d("SPLASH_DEBUG", "✅ Token geçerli. Direkt Main'e gidiliyor.")
                _destination.value = SplashDestination.Main
            }
        }
    }
}