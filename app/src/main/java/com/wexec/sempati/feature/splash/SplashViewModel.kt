package com.wexec.sempati.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.data.StatusCodeConstant
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import com.wexec.sempati.core.common.util.JwtUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

// Gidilecek Rotaları Tanımlıyoruz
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
            val isOnboardingSeen = dataStoreManager.isOnboardingSeen.firstOrNull() ?: false
            if (!isOnboardingSeen) {
                _destination.value = SplashDestination.Onboarding
                return@launch
            }

            val accessToken = dataStoreManager.getAccessToken.firstOrNull()
            val refreshToken = dataStoreManager.getRefreshToken.firstOrNull()

            if (accessToken.isNullOrEmpty()) {
                _destination.value = SplashDestination.Login
                return@launch
            }

            if (JwtUtils.isTokenExpired(accessToken)) {
                if (!refreshToken.isNullOrEmpty()) {
                    try {
                        val response =
                            apiService.refreshTokenSync(RefreshTokenRequest(refreshToken))

                        if (response.code == StatusCodeConstant.SUCCESS_CODE && response.payload != null) {
                            dataStoreManager.saveTokens(
                                response.payload.accessToken,
                                response.payload.refreshToken
                            )
                            _destination.value = SplashDestination.Main
                        } else {
                            dataStoreManager.clearAll()
                            _destination.value = SplashDestination.Login
                        }
                    } catch (e: Exception) {
                        dataStoreManager.clearAll()
                        _destination.value = SplashDestination.Login
                    }
                } else {
                    _destination.value = SplashDestination.Login
                }
            } else {
                _destination.value = SplashDestination.Main
            }
        }
    }
}