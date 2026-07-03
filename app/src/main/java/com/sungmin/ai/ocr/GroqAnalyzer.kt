package com.sungmin.ai.ocr

import com.google.gson.Gson
import com.sungmin.ai.BuildConfig
import com.sungmin.ai.data.api.GroqApiService
import com.sungmin.ai.data.api.model.GroqMessage
import com.sungmin.ai.data.api.model.GroqRequest
import com.sungmin.ai.data.api.model.ParsedReceipt
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroqAnalyzer @Inject constructor(
    private val apiService: GroqApiService
) {
    private val gson = Gson()

    suspend fun analyzeReceipt(text: String): ParsedReceipt? {
        val apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}"
        if (BuildConfig.GROQ_API_KEY.isBlank()) return null

        val prompt = """
            Extract receipt information from the following OCR text.
            Respond ONLY with a JSON object containing:
            - merchant_name: Name of the store (String)
            - amount: Total amount (Integer)
            - date: Date of purchase (YYYY-MM-DD format)
            - category: One of [식비, 카페, 쇼핑, 생활, 교통, 기타]
            
            Text:
            $text
        """.trimIndent()

        val request = GroqRequest(
            messages = listOf(
                GroqMessage(role = "system", content = "You are a receipt analysis assistant. You output only structured JSON."),
                GroqMessage(role = "user", content = prompt)
            )
        )

        return try {
            val response = apiService.getCompletion(apiKey, request)
            val jsonContent = response.choices.firstOrNull()?.message?.content ?: return null
            gson.fromJson(jsonContent, ParsedReceipt::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
