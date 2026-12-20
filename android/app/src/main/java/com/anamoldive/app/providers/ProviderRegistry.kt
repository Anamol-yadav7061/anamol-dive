package com.anamoldive.app.providers

import com.anamoldive.app.settings.KeyVault
import com.anamoldive.app.settings.SettingsStore

/**
 * Builds provider instances from stored keys and settings.
 * Selects "fast" vs "smart" model based on user preference.
 */
class ProviderRegistry(
    private val keyVault: KeyVault,
    private val settings: SettingsStore
) {
    fun fast(): ModelProvider? = build(settings.fastProvider)
    fun smart(): ModelProvider? = build(settings.smartProvider)

    fun build(typeName: String): ModelProvider? {
        val type = runCatching { ProviderType.valueOf(typeName) }.getOrNull() ?: return null
        return build(type)
    }

    fun build(type: ProviderType): ModelProvider? {
        return when (type) {
            ProviderType.GEMINI -> {
                val key = keyVault.getGeminiKey()
                if (key.isBlank()) null else GeminiProvider(apiKey = key, model = settings.geminiModel)
            }
            ProviderType.CLAUDE -> {
                val key = keyVault.getClaudeKey()
                if (key.isBlank()) null else ClaudeProvider(apiKey = key, model = settings.claudeModel)
            }
            ProviderType.OPENAI -> {
                val key = keyVault.getOpenAiKey()
                if (key.isBlank()) null else OpenAIProvider(apiKey = key, model = settings.openAiModel)
            }
            ProviderType.CUSTOM -> {
                val base = keyVault.getCustomBaseUrl()
                val model = keyVault.getCustomModel().ifBlank { "gpt-4o-mini" }
                val key = keyVault.getCustomKey() // optional for some local endpoints
                if (base.isBlank()) null else CustomOpenAIProvider(apiKey = key, model = model, baseUrl = base)
            }
        }
    }

    fun available(): List<ProviderType> = ProviderType.values().filter { build(it) != null }
}
