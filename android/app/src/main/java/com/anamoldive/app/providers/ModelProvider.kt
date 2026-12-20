package com.anamoldive.app.providers

/** Supported provider backends. */
enum class ProviderType(val label: String) {
    GEMINI("Gemini"),
    CLAUDE("Claude"),
    OPENAI("OpenAI"),
    CUSTOM("Custom (OpenAI-compatible)")
}

/**
 * Common interface for model providers. Implementations must:
 * - stream tokens via [onToken] as they arrive
 * - return the full final text on success
 * - never log API keys
 * - provide clear error messages
 */
interface ModelProvider {
    val type: ProviderType
    val model: String

    suspend fun streamGoal(
        systemPrompt: String,
        userPrompt: String,
        onToken: (String) -> Unit = {}
    ): Result<String>
}

data class ProviderConfig(
    val type: ProviderType,
    val apiKey: String,
    val model: String,
    val baseUrl: String = "" // for CUSTOM
)
