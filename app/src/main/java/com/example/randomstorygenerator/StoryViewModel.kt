
package com.example.randomstorygenerator

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class UiState(val loading: Boolean = false, val storyText: String = "")

/**
 * Simple ViewModel-like class (no AndroidX ViewModel dependency to keep the sample small).
 * Uses coroutines to perform network request off the main thread.
 */
class StoryViewModel {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    private val client = OkHttpClient()

    // Configure these in local.properties or replace with your endpoint and API key.
    // For Google Gemini, see docs: https://ai.google.dev/gemini-api/docs/quickstart
    private val apiEndpoint = BuildConfig.GEMINI_ENDPOINT // e.g. "https://api.ai.google/v1/models/gemini-2.5-flash:generateContent"
    private val apiKey = BuildConfig.GEMINI_API_KEY // store API key in gradle safe way (see README)

    fun generateStory() {
        scope.launch {
            _uiState.value = UiState(loading = true, storyText = "")
            val result = withContext(Dispatchers.IO) {
                try {
                    val prompt = """Write a short (3-5 paragraph) imaginative random story suitable for a short Android demo app. Keep it engaging and original."""

                    // Build a JSON body compatible with server/SDK you're calling.
                    // The exact schema depends on the API (Gemini/Vertex/AI Studio). Adjust accordingly.
                    val bodyJson = JSONObject().apply {
                        put("model", "gemini-2.5-flash")
                        put("prompt", prompt)
                    }.toString()

                    val mediaType = "application/json; charset=utf-8".toMediaType()
                    val body = bodyJson.toRequestBody(mediaType)

                    val requestBuilder = Request.Builder()
                        .url(apiEndpoint)
                        .post(body)
                        .addHeader("Content-Type", "application/json")

                    // If API uses API key in header (common): Authorization or x-api-key. Update as needed.
                    if (apiKey.isNotBlank()) {
                        requestBuilder.addHeader("Authorization", "Bearer $apiKey")
                    }

                    val request = requestBuilder.build()
                    val response = client.newCall(request).execute()
                    if (!response.isSuccessful) {
                        "Error: ${'$'}{response.code} ${'$'}{response.message}"
                    } else {
                        // This is conservative: many Gemini/Vertex endpoints return structured JSON.
                        // We try to extract a `text` or `output` field if present; otherwise return raw body.
                        val respBody = response.body?.string() ?: "(empty)"
                        try {
                            val j = JSONObject(respBody)
                            when {
                                j.has("text") -> j.getString("text")
                                j.has("output") -> j.getString("output")
                                j.has("candidates") -> j.getJSONArray("candidates").getJSONObject(0).optString("content", respBody)
                                else -> respBody
                            }
                        } catch (e: Exception) {
                            respBody
                        }
                    }
                } catch (e: Exception) {
                    "Network error: ${'$'}{e.message}"
                }
            }

            _uiState.value = UiState(loading = false, storyText = result.toString())
        }
    }
}
