package com.wexec.sempati.core.common.di

import okhttp3.Interceptor
import okhttp3.Response

class ErrorHandlingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (!response.isSuccessful) {
            return response.newBuilder()
                .code(200)
                .message(response.message)
                .build()
        }
        return response
    }
}