package com.recraft.aistudio

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional cloud-provider settings. The API key is stored in EncryptedSharedPreferences and is
 * never bundled, logged or committed. Local editing never requires these values.
 */
class SettingsStore(private val context: Context) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "recraft_secure_settings",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var provider: String
        get() = prefs.getString("provider", "None") ?: "None"
        set(value) = prefs.edit().putString("provider", value).apply()

    var baseUrl: String
        get() = prefs.getString("base_url", "") ?: ""
        set(value) = prefs.edit().putString("base_url", value).apply()

    var apiKey: String
        get() = prefs.getString("api_key", "") ?: ""
        set(value) = prefs.edit().putString("api_key", value).apply()

    var model: String
        get() = prefs.getString("model", "") ?: ""
        set(value) = prefs.edit().putString("model", value).apply()

    var defaultResolution: String
        get() = prefs.getString("resolution", "1080p") ?: "1080p"
        set(value) = prefs.edit().putString("resolution", value).apply()

    var defaultAspect: String
        get() = prefs.getString("aspect", "16:9") ?: "16:9"
        set(value) = prefs.edit().putString("aspect", value).apply()

    var defaultCodec: String
        get() = prefs.getString("codec", "H.264") ?: "H.264"
        set(value) = prefs.edit().putString("codec", value).apply()

    fun clearProvider() {
        prefs.edit()
            .remove("provider")
            .remove("base_url")
            .remove("api_key")
            .remove("model")
            .apply()
    }

    fun hasProviderKey(): Boolean = apiKey.isNotBlank()

    /**
     * Real connectivity check against an OpenAI-compatible /models endpoint. Returns a readable result.
     * Nothing is sent except the bearer token and a GET request.
     */
    fun testConnection(): Result<String> = runCatching {
        val url = baseUrl.trim().trimEnd('/')
        if (url.isBlank()) error("Base URL is empty")
        val connection = (URL("$url/models").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            if (apiKey.isNotBlank()) setRequestProperty("Authorization", "Bearer $apiKey")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                val body = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                error("HTTP $code ${body.take(180)}".trim())
            }
            "Connected — HTTP $code"
        } finally {
            connection.disconnect()
        }
    }
}
