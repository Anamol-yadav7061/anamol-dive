package com.anamoldive.app.providers

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Claude (Anthropic) streaming provider.
 * Endpoint: https://api.anthropic.com/v1/messages
 * Headers: x-api-key, anthropic-version: 2023-06-01
 */
class ClaudeProvider(
    private val apiKey: String,
    override val model: String,
    private val client: OkHttpClient = defaultClient()
) : ModelProvider {

    override val type: ProviderType = ProviderType.CLAUDE

    override suspend fun streamGoal(systemPrompt: String, userPrompt: String, onToken: (String) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val bodyJson = """
                    {
                      "model": ${jsonString(model)},
                      "max_tokens": 1024,
                      "stream": true,
                      "system": ${jsonString(systemPrompt)},
                      "messages": [
                        {"role":"user","content": ${jsonString(userPrompt)}}
                      ]
                    }
                """.trimIndent()
                val req = Request.Builder()
                    .url("https://api.anthropic.com/v1/messages")
                    .addHeader("x-api-key", apiKey)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("content-type", "application/json")
                    .post(bodyJson.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val err = resp.body?.string()?.take(300) ?: ""
                        return@withContext Result.failure(IllegalStateException("Claude error ${resp.code}: $err"))
                    }
                    val source = resp.body?.source() ?: return@withContext Result.failure(IllegalStateException("Empty response"))
                    val full = StringBuilder()
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: break
                        if (!line.startsWith("data:")) continue
                        val payload = line.removePrefix("data:").trim()
                        if (payload.isBlank() || payload == "[DONE]") continue
                        val text = extractClaudeDelta(payload)
                        if (text.isNotEmpty()) { full.append(text); onToken(text) }
                    }
                    Result.success(full.toString())
                }
            } catch (t: Throwable) {
                Result.failure(IllegalStateException("Claude request failed: ${t.message}", t))
            }
        }

    private fun extractClaudeDelta(payload: String): String {
        return try {
            val obj = JsonParser.parseString(payload).asJsonObject
            val type = obj.get("type")?.asString ?: ""
            if (type == "content_block_delta") {
                val delta = obj.getAsJsonObject("delta")
                delta?.get("text")?.asString ?: ""
            } else if (type == "error") {
                ""
            } else {
                // Some events may carry text differently; ignore safely.
                ""
            }
        } catch (_: Throwable) { "" }
    }
}
