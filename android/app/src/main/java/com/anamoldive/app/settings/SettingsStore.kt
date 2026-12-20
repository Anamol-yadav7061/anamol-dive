package com.anamoldive.app.settings

import android.content.Context
import android.content.SharedPreferences
import com.anamoldive.app.control.ControlMode

/**
 * Lightweight persisted app settings (non-secret). Uses SharedPreferences to avoid
 * adding a DataStore dependency.
 */
class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("anamol_settings", Context.MODE_PRIVATE)

    var controlMode: ControlMode
        get() = runCatching { ControlMode.valueOf(prefs.getString("control_mode", ControlMode.DEMO.name)!!) }
            .getOrDefault(ControlMode.DEMO)
        set(value) = prefs.edit().putString("control_mode", value.name).apply()

    var darkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", false)
        set(value) = prefs.edit().putBoolean("dark_theme", value).apply()

    var language: String
        get() = prefs.getString("language", "en") ?: "en" // "en" or "hi"
        set(value) = prefs.edit().putString("language", value).apply()

    var reduceMotion: Boolean
        get() = prefs.getBoolean("reduce_motion", false)
        set(value) = prefs.edit().putBoolean("reduce_motion", value).apply()

    var maxSteps: Int
        get() = prefs.getInt("max_steps", 20)
        set(value) = prefs.edit().putInt("max_steps", value.coerceIn(1, 100)).apply()

    var blockedApps: Set<String>
        get() = prefs.getStringSet("blocked_apps", setOf("com.android.phone", "com.google.android.apps.walletnfcrel")) ?: emptySet()
        set(value) = prefs.edit().putStringSet("blocked_apps", value).apply()

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    var geminiModel: String
        get() = prefs.getString("gemini_model", "gemini-1.5-flash") ?: "gemini-1.5-flash"
        set(value) = prefs.edit().putString("gemini_model", value).apply()

    var claudeModel: String
        get() = prefs.getString("claude_model", "claude-3-5-sonnet-latest") ?: "claude-3-5-sonnet-latest"
        set(value) = prefs.edit().putString("claude_model", value).apply()

    var openAiModel: String
        get() = prefs.getString("openai_model", "gpt-4o-mini") ?: "gpt-4o-mini"
        set(value) = prefs.edit().putString("openai_model", value).apply()

    var fastProvider: String
        get() = prefs.getString("fast_provider", "GEMINI") ?: "GEMINI"
        set(value) = prefs.edit().putString("fast_provider", value).apply()

    var smartProvider: String
        get() = prefs.getString("smart_provider", "OPENAI") ?: "OPENAI"
        set(value) = prefs.edit().putString("smart_provider", value).apply()

    fun clearLogs() {
        // Logs are in-memory for this build; hook for future persistent logs.
    }
}
