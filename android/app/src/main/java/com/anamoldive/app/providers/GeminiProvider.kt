package com.anamoldive.app.providers

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.BufferedReader
import java.util.concurrent.TimeUnit

/**
 * Gemini streaming provider.
 * Endpoint: https://generativelanguage.googleapis.com/v1beta/models/{model}:streamGenerateContent?key=KEY
 * Uses SSE-like chunked JSON lines; we parse each line/fragment defensively.
 */
class GeminiProvider(
    private val apiKey: String,
    override val model: String,
    private val client: OkHttpClient = defaultClient()
) : ModelProvider {

    override val type: ProviderType = ProviderType.GEMINI

    override suspend fun streamGoal(systemPrompt: String, userPrompt: String, onToken: (String) -> Unit): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse&key=$apiKey"
                val bodyJson = """
                    {
                      "systemInstruction": {"parts":[{"text": ${jsonString(systemPrompt)}}]},
                      "contents":[{"role":"user","parts":[{"text": ${jsonString(userPrompt)}}]}],
                      "generationConfig":{"temperature":0.4}
                    }
                """.trimIndent()
                val req = Request.Builder()
                    .url(url)
                    .post(bodyJson.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val err = resp.body?.string()?.take(300) ?: ""
                        return@withContext Result.failure(IllegalStateException("Gemini error ${resp.code}: $err"))
                    }
                    val source = resp.body?.source() ?: return@withContext Result.failure(IllegalStateException("Empty response"))
                    val full = StringBuilder()
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: break
                        val payload = when {
                            line.startsWith("data:") -> line.removePrefix("data:").trim()
                            line.startsWith("{") || line.startsWith("[") -> line.trim()
                            else -> continue
                        }
                        if (payload.isBlank() || payload == "[DONE]") continue
                        val text = extractGeminiText(payload)
                        if (text.isNotEmpty()) { full.append(text); onToken(text) }
                    }
                    Result.success(full.toString())
                }
            } catch (t: Throwable) {
                Result.failure(IllegalStateException("Gemini request failed: ${t.message}", t))
            }
        }

    private fun extractGeminiText(payload: String): String {
        return try {
            val root = JsonParser.parseString(payload)
            val obj = when {
                root.isJsonArray -> root.asJsonArray.firstOrNull()?.asJsonObject
                root.isJsonObject -> root.asJsonObject
                else -> null
            } ?: return ""
            val candidates = obj.getAsJsonArray("candidates") ?: return ""
            val cand = candidates.firstOrNull()?.asJsonObject ?: return ""
            val content = cand.getAsJsonObject("content") ?: return ""
            val parts = content.getAsJsonArray("parts") ?: return ""
            buildString {
                for (p in parts) {
                    val t = p.asJsonObject.get("text")?.asString
                    if (!t.isNullOrEmpty()) append(t)
                }
            }
        } catch (_: Throwable) {
            ""
        }
    }
}
