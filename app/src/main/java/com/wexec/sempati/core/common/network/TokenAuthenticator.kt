package com.wexec.sempati.core.common.network

import android.util.Log
import com.wexec.sempati.core.common.api.AuthApiService
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.model.RefreshTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class TokenAuthenticator @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val apiServiceProvider: Provider<AuthApiService>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // 1. Güvenlik Kilidi: Eğer 3 kere denediysek ve hala 401 alıyorsak vazgeç.
        if (response.responseCount >= 3) return null

        return runBlocking {
            if (response.request.url.toString().contains("auth/refresh-token")) {
                dataStoreManager.clearAll()
                return@runBlocking null
            }

            val refreshToken = dataStoreManager.getRefreshToken.first()
            Log.d("TOKEN_AUTH", "Refresh Token: ${refreshToken?.take(20)}...") // İlk 20 karakter

            if (refreshToken.isNullOrEmpty()) {
                return@runBlocking null
            }

            val apiResponse = try {
                apiServiceProvider.get().refreshTokenSync(
                    RefreshTokenRequest(refreshToken)
                )
            } catch (e: Exception) {
                null
            }

            if (apiResponse != null && apiResponse.code == 200 && apiResponse.payload != null) {
                val newAccess = apiResponse.payload.accessToken
                val newRefresh = apiResponse.payload.refreshToken

                dataStoreManager.saveTokens(newAccess, newRefresh)

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            } else {
                dataStoreManager.clearAll()
                null
            }
        }
    }
}

private val Response.responseCount: Int
    get() {
        var result = 1
        var prior = priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }