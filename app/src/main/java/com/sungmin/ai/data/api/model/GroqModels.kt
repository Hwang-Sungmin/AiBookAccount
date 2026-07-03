package com.sungmin.ai.data.api.model

import com.google.gson.annotations.SerializedName

data class GroqRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<GroqMessage>,
    val temperature: Float = 0.1f,
    @SerializedName("response_format")
    val responseFormat: GroqResponseFormat = GroqResponseFormat()
)

data class GroqMessage(
    val role: String,
    val content: String
)

data class GroqResponseFormat(
    val type: String = "json_object"
)

data class GroqResponse(
    val choices: List<GroqChoice>
)

data class GroqChoice(
    val message: GroqMessage
)

data class ParsedReceipt(
    @SerializedName("merchant_name")
    val merchantName: String,
    val amount: Int,
    val date: String,
    val category: String
)
