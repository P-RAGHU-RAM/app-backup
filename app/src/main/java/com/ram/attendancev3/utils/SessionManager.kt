package com.ram.attendancev3.utils

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.JsonParser

class SessionManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedSharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveAuthToken(token: String) {
        encryptedSharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getAuthToken(): String? {
        return encryptedSharedPreferences.getString("auth_token", null)
    }

    fun getUserRole(): String? {
        val token = getAuthToken() ?: return null
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return null

            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val jsonPayload = JsonParser.parseString(payload).asJsonObject
            jsonPayload.get("role")?.asString
        } catch (e: Exception) {
            null
        }
    }

    fun getUserId(): String? {
        val token = getAuthToken() ?: return null
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return null

            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val jsonPayload = JsonParser.parseString(payload).asJsonObject
            jsonPayload.get("userId")?.asString
        } catch (e: Exception) {
            null
        }
    }

    fun clearSession() {
        encryptedSharedPreferences.edit().clear().apply()
    }
}

