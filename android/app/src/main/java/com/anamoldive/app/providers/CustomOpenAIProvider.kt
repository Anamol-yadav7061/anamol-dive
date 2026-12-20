package com.anamoldive.app.providers

/**
 * Custom OpenAI-compatible provider. User supplies base URL + model (+ optional key).
 * The base URL should point to the chat completions endpoint or a compatible root;
 * we normalize to end with /v1/chat/completions when a bare host is given.
 */
class CustomOpenAIProvider(
    apiKey: String,
    model: String,
    baseUrl: String
) : OpenAIProvider(
    apiKey = apiKey,
    model = model,
    endpoint = normalizeEndpoint(baseUrl)
) {
    override val type: ProviderType = ProviderType.CUSTOM
}

private fun normalizeEndpoint(baseUrl: String): String {
    val trimmed = baseUrl.trim().removeSuffix("/")
    return when {
        trimmed.endsWith("/chat/completions") -> trimmed
        trimmed.endsWith("/v1") -> "$trimmed/chat/completions"
        else -> "$trimmed/v1/chat/completions"
    }
}
