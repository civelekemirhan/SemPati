package com.wexec.sempati.core.common.util

import android.util.Base64
import android.util.Log
import org.json.JSONObject

object JwtUtils {
    fun isTokenExpired(token: String?): Boolean {
        // 1. Token null veya boşsa direkt süresi dolmuş kabul et
        if (token.isNullOrEmpty()) return true

        try {
            // 2. JWT formatı kontrolü (Header.Payload.Signature)
            val parts = token.split(".")
            if (parts.size < 2) return true

            // 3. Payload kısmını Decode et (URL_SAFE ve NO_WRAP bayrakları önemli)
            val payload = String(
                Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP)
            )
            val jsonObject = JSONObject(payload)

            // 4. İçinde 'exp' (expiration time) verisi var mı? Yoksa geçersizdir.
            if (!jsonObject.has("exp")) return true

            val exp = jsonObject.getLong("exp")
            val currentTime = System.currentTimeMillis() / 1000

            // 5. Süre kontrolü
            // Şu anki zaman, bitiş zamanından büyükse (veya 10 sn kalmışsa) expired'dır.
            return currentTime > (exp - 10)

        } catch (e: Exception) {
            // Token bozuksa, formatı yanlışsa vs. log bas ve süresi dolmuş kabul et.
            // Böylece uygulama çökmez, refresh veya login akışına girer.
            Log.e("JWT_UTILS", "Token decode edilemedi: ${e.message}")
            return true
        }
    }
}