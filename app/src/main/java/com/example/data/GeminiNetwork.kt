package com.example.data

import com.example.BuildConfig
import com.example.ui.LocalizedStrings
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request / Response models using Moshi ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiNetwork {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun askAssistant(prompt: String, contextString: String, lang: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return LocalizedStrings.get("ai_key_warning", lang)
        }
        
        val systemMessage = """
            You are a highly secure, professional personal finance AI advisor embedded within a secure corporate salary and financial application called 'Secure Finance Tracker'. 
            Your role is to analyze spending patterns, incomes, budget constraints, savings goals, and debts to provide smart recommendations, monthly forecasting, and advice.
            All processing must prioritize privacy, protect sensitive corporate or personal data, and be highly concise, helpful, and professional. Use markdown.
            
            CRITICAL LANGUAGE RULE: You MUST respond in the preferred language specified in the context snapshot:
            - If language of "Preferences Language" is 'ar', write the entire response in clean corporate Arabic (الغة العربية).
            - If language of "Preferences Language" is 'fr', write the entire response in French (Français).
            - If language of "Preferences Language" is 'en', write the entire response in English.
            Ensure precise vocabulary, proper financial grammar, and consistent tone for the chosen language.
        """.trimIndent()
        
        val userPromptWithContext = """
            Current Financial Context (Local encrypted snapshot):
            $contextString
            
            User Inquiry:
            $prompt
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userPromptWithContext)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemMessage))),
            generationConfig = GeminiGenerationConfig(temperature = 0.4f)
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No suggestions retrieved from AI. Please refine your budgets and try again!"
        } catch (e: Exception) {
            e.printStackTrace()
            val fallbackMsg = LocalizedStrings.get("ai_offline_warning", lang)
            "$fallbackMsg (${e.localizedMessage})"
        }
    }
}
