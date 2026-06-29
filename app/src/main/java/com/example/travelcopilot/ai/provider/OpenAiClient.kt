package com.example.travelcopilot.ai.client

import com.example.travelcopilot.ai.provider.ApiKeyProvider
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSource
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAiClient @Inject constructor(
    private val apiKeyProvider: ApiKeyProvider
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS) // IMPORTANT: streaming must not time out
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    // =====================================================
    // NON-STREAMING COMPLETION
    // =====================================================

    fun complete(messages: List<Map<String, String>>): String {

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer ${apiKeyProvider.getOpenAiKey()}")
            .addHeader("Content-Type", "application/json")
            .post(buildRequestBody(messages, stream = false))
            .build()

        client.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                throw IOException("OpenAI error: ${response.code} ${response.message}")
            }

            val body = response.body?.string() ?: ""

            return extractContent(body)
        }
    }

    // =====================================================
    // STREAMING COMPLETION (SSE)
    // =====================================================

    fun streamCompletion(
        messages: List<Map<String, String>>,
        onToken: (String) -> Unit,
        onDone: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer ${apiKeyProvider.getOpenAiKey()}")
            .addHeader("Content-Type", "application/json")
            .post(buildRequestBody(messages, stream = true))
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                onError(e)
            }

            override fun onResponse(call: Call, response: Response) {

                if (!response.isSuccessful) {
                    onError(IOException("HTTP ${response.code}"))
                    return
                }

                val source: BufferedSource = response.body?.source()
                    ?: run {
                        onError(IllegalStateException("Empty response body"))
                        return
                    }

                try {
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: continue

                        // OpenAI SSE format: "data: {...}" or "data: [DONE]"
                        if (line.startsWith("data:")) {

                            val data = line.removePrefix("data:").trim()

                            if (data == "[DONE]") {
                                onDone()
                                return
                            }

                            val token = parseDelta(data)
                            if (token.isNotBlank()) {
                                onToken(token)
                            }
                        }
                    }

                    onDone()

                } catch (e: Exception) {
                    onError(e)
                }
            }
        })
    }

    // =====================================================
    // REQUEST BUILDING
    // =====================================================

    private fun buildRequestBody(
        messages: List<Map<String, String>>,
        stream: Boolean
    ): RequestBody {

        val messagesJson = messages.joinToString(",", prefix = "[", postfix = "]") {
            """{"role":"${it["role"]}","content":${it["content"]!!.jsonEscape()}}"""
        }

        val json = """
            {
              "model": "gpt-4o-mini",
              "messages": $messagesJson,
              "temperature": 0.7,
              "stream": $stream
            }
        """.trimIndent()

        return json.toRequestBody("application/json".toMediaType())
    }

    // =====================================================
    // RESPONSE PARSING
    // =====================================================

    private fun extractContent(json: String): String {
        return try {
            val obj = JSONObject(json)
            obj.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseDelta(data: String): String {
        return try {
            val obj = JSONObject(data)
            obj.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("delta")
                .optString("content", "")
        } catch (e: Exception) {
            ""
        }
    }

    // =====================================================
    // UTIL
    // =====================================================

    private fun String.jsonEscape(): String {
        return JSONObject.quote(this)
    }
}