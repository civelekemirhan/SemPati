package com.wexec.sempati.core.common.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore by preferencesDataStore(name = "sempati_prefs")

class DataStoreManager @Inject constructor(
    private val context: Context
) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val IS_ONBOARDING_SEEN_KEY = booleanPreferencesKey("is_onboarding_seen")
        private val USER_DATA_KEY = stringPreferencesKey("user_data_cache")
        private val REMEMBER_ME_KEY = booleanPreferencesKey("remember_me")
        private val USER_ID = intPreferencesKey("user_id")

        val FCM_TOKEN_KEY = stringPreferencesKey("fcm_token")
    }


    suspend fun saveFcmToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[FCM_TOKEN_KEY] = token
        }
    }

    val getFcmToken: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[FCM_TOKEN_KEY] }
    val isOnboardingSeen: Flow<Boolean> = context.dataStore.data.map {
        it[IS_ONBOARDING_SEEN_KEY] ?: false
    }

    suspend fun setOnboardingSeen() {
        context.dataStore.edit { it[IS_ONBOARDING_SEEN_KEY] = true }
    }

    val getAccessToken: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN_KEY] }
    val getRefreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN_KEY] }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit {
            it[ACCESS_TOKEN_KEY] = accessToken
            it[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    val getRememberMe: Flow<Boolean> = context.dataStore.data.map {
        it[REMEMBER_ME_KEY] ?: false
    }

    suspend fun saveRememberMe(isRemember: Boolean) {
        context.dataStore.edit {
            it[REMEMBER_ME_KEY] = isRemember
        }
    }

    val getUserId: Flow<Int?> = context.dataStore.data.map {
        it[USER_ID]
    }

    suspend fun setUserId(userId: Int) {
        context.dataStore.edit {
            it[USER_ID] = userId
        }
    }
    suspend fun clearAll() {
        context.dataStore.edit {
            it.remove(ACCESS_TOKEN_KEY)
            it.remove(REFRESH_TOKEN_KEY)
            it.remove(USER_DATA_KEY)
            it.remove(REMEMBER_ME_KEY)
            it.remove(FCM_TOKEN_KEY)
        }
    }
}