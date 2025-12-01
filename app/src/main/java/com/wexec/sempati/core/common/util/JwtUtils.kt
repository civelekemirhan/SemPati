package com.wexec.sempati.core.common.util

import android.util.Base64
import org.json.JSONObject

object JwtUtils {
    fun isTokenExpired(token: String?): Boolean {
        if (token.isNullOrEmpty()) return true
        try {
            val parts = token.split(".")
            if (parts.size < 2) return true

            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val jsonObject = JSONObject(payload)

            if (!jsonObject.has("exp")) return true

            val exp = jsonObject.getLong("exp")
            val currentTime = System.currentTimeMillis() / 1000

            return currentTime > (exp - 10)
        } catch (e: Exception) {
            return true
        }
    }
}