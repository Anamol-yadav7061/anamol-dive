package com.anamoldive.app.providers

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * OpenAI chat completions streaming provider.
 * Endpoint: https://api.openai.com/v1/chat/completions (stream:true)
 */
open class OpenAIProvider(
    private val apiKey: String,
    override val model: String,
    private val client: OkHttpClient = defaultClient(),
    private val endpoint: String = "https://api.openai.com/v1/chat/completions"
) : ModelProvider {

    override val type: ProviderType = ProviderType.OPENAI

    override suspend fun streamGoal(systemPrompt: String, userPrompt: String, onToken: (String) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val bodyJson = """
                    {
                      "model": ${jsonString(model)},
                      "stream": true,
                      "messages": [
                        {"role":"system","content": ${jsonString(systemPrompt)}},
                        {"role":"user","content": ${jsonString(userPrompt)}}
                      ],
                      "temperature": 0.4
                    }
                """.trimIndent()
                val builder = Request.Builder()
                    .url(endpoint)
                    .addHeader("Content-Type", "application/json")
                    .post(bodyJson.toRequestBody("application/json".toMediaType()))
                if (apiKey.isNotBlank()) builder.addHeader("Authorization", "Bearer $apiKey")
                val req = builder.build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val err = resp.body?.string()?.take(300) ?: ""
                        return@withContext Result.failure(IllegalStateException("OpenAI-compatible error ${resp.code}: $err"))
                    }
                    val source = resp.body?.source() ?: return@withContext Result.failure(IllegalStateException("Empty response"))
                    val full = StringBuilder()
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: break
                        if (!line.startsWith("data:")) continue
                        val payload = line.removePrefix("data:").trim()
                        if (payload.isBlank() || payload == "[DONE]") continue
                        val text = extractOpenAiDelta(payload)
                        if (text.isNotEmpty()) { full.append(text); onToken(text) }
                    }
                    Result.success(full.toString())
                }
            } catch (t: Throwable) {
                Result.failure(IllegalStateException("OpenAI-compatible request failed: ${t.message}", t))
            }
        }

    private fun extractOpenAiDelta(payload: String): String {
        return try {
            val obj = JsonParser.parseString(payload).asJsonObject
            val choices = obj.getAsJsonArray("choices") ?: return ""
            val delta = choices.firstOrNull()?.asJsonObject?.getAsJsonObject("delta") ?: return ""
            delta.get("content")?.asString ?: ""
        } catch (_: Throwable) { "" }
    }
}
