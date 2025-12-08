package com.wexec.sempati.core.common.network

import android.util.Log
import com.wexec.sempati.core.common.data.DataStoreManager
import com.wexec.sempati.core.common.util.ApiConstants
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()

        // Login/Register isteklerine token ekleme
        if (url.contains(ApiConstants.Auth.LOGIN) ||
            url.contains(ApiConstants.Auth.REGISTER) ||
            url.contains(ApiConstants.Auth.REFRESH_TOKEN) ||
            url.contains(ApiConstants.Auth.FORGOT_PASSWORD) ||
            url.contains(ApiConstants.Auth.VERIFY_RESET_CODE)
        ) {
            return chain.proceed(request)
        }

        // Token'ı senkron olarak al
        val token = runBlocking {
            try {
                dataStoreManager.getAccessToken.first()
            } catch (e: Exception) {
                null
            }
        }

        return if (!token.isNullOrEmpty()) {
            val newRequest = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            Log.e("AUTH", "Token bulunamadı! 403 Hatası Muhtemel. URL: $url")
            chain.proceed(request)
        }
    }
}