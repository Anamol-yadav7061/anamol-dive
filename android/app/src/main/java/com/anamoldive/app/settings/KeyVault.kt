package com.anamoldive.app.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Stores sensitive API keys per signed-in user using Android Keystore-backed encryption.
 * Keys are never logged. Call [clear] on sign-out.
 */
class KeyVault(context: Context, userId: String) {

    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "anamol_vault_${userId.ifBlank { "default" }}",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveGeminiKey(key: String) = put("key_gemini", key)
    fun saveClaudeKey(key: String) = put("key_claude", key)
    fun saveOpenAiKey(key: String) = put("key_openai", key)
    fun saveCustomKey(key: String) = put("key_custom", key)
    fun saveCustomBaseUrl(url: String) = put("custom_base_url", url)
    fun saveCustomModel(model: String) = put("custom_model", model)

    fun getGeminiKey(): String = get("key_gemini")
    fun getClaudeKey(): String = get("key_claude")
    fun getOpenAiKey(): String = get("key_openai")
    fun getCustomKey(): String = get("key_custom")
    fun getCustomBaseUrl(): String = get("custom_base_url")
    fun getCustomModel(): String = get("custom_model")

    fun hasAnyKey(): Boolean = listOf(getGeminiKey(), getClaudeKey(), getOpenAiKey(), getCustomKey()).any { it.isNotBlank() }

    /** Remove all secrets for this user. */
    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun put(key: String, value: String) {
        prefs.edit().putString(key, value.trim()).apply()
    }

    private fun get(key: String): String = prefs.getString(key, "") ?: ""
}
