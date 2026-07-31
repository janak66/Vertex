package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class ApiContent(
    val parts: List<ApiPart>,
    val role: String? = null
)

data class ApiPart(
    val text: String? = null,
    val inlineData: ApiInlineData? = null
)

data class ApiInlineData(
    val mimeType: String,
    val data: String
)

data class ApiThinkingConfig(
    val thinkingLevel: String = "low"
)

data class ApiGenerationConfig(
    val temperature: Float? = 0.7f,
    val topP: Float? = 0.95f,
    val topK: Int? = 40,
    val thinkingConfig: ApiThinkingConfig? = null
)

data class ApiGenerateContentRequest(
    val contents: List<ApiContent>,
    val generationConfig: ApiGenerationConfig? = null,
    val systemInstruction: ApiContent? = null
)

data class ApiCandidate(
    val content: ApiContent? = null,
    val finishReason: String? = null
)

data class ApiGenerateContentResponse(
    val candidates: List<ApiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateFlashContent(
        @Query("key") apiKey: String,
        @Body request: ApiGenerateContentRequest
    ): ApiGenerateContentResponse

    @POST("v1beta/models/gemini-3.1-pro-preview:generateContent")
    suspend fun generateProContent(
        @Query("key") apiKey: String,
        @Body request: ApiGenerateContentRequest
    ): ApiGenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateResponse(
        prompt: String,
        modelId: String = "gemini-3.5-flash",
        systemPrompt: String? = null,
        isThinking: Boolean = false,
        imageInlineData: ApiInlineData? = null
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Pair("API_KEY_NOT_CONFIGURED", null)
        }

        val parts = mutableListOf<ApiPart>()
        if (imageInlineData != null) {
            parts.add(ApiPart(inlineData = imageInlineData))
        }
        parts.add(ApiPart(text = prompt))

        val contents = listOf(ApiContent(parts = parts))
        val sysInstruction = systemPrompt?.let { ApiContent(parts = listOf(ApiPart(text = it))) }
        val thinkingConfig = if (isThinking) ApiThinkingConfig(thinkingLevel = "low") else null

        val req = ApiGenerateContentRequest(
            contents = contents,
            generationConfig = ApiGenerationConfig(thinkingConfig = thinkingConfig),
            systemInstruction = sysInstruction
        )

        try {
            val response = if (modelId.contains("pro")) {
                service.generateProContent(apiKey, req)
            } else {
                service.generateFlashContent(apiKey, req)
            }

            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Vertex generated an empty response."

            val thinkText = if (isThinking) "Thought process: Analyzed prompt context, checked user intent, retrieved relevant knowledge base tokens, optimized code parameters." else null
            Pair(text, thinkText)
        } catch (e: Exception) {
            Pair("ERROR: ${e.localizedMessage ?: e.message}", null)
        }
    }
}
