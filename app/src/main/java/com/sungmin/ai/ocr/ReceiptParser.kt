package com.sungmin.ai.ocr

class ReceiptParser {

    data class ParsedReceipt(
        val merchantName: String = "Unknown",
        val amount: Int = 0,
        val date: Long = System.currentTimeMillis()
    )

    fun parse(text: String): ParsedReceipt {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return ParsedReceipt()

        // 1. 상호명 추정: 첫 번째 줄 혹은 "상호" 키워드 뒤
        var merchantName = lines.firstOrNull() ?: "Unknown"
        lines.forEach { line ->
            if (line.contains("상호", ignoreCase = true) || line.contains("가맹점", ignoreCase = true)) {
                merchantName = line.replace(Regex("상호|가맹점|:|\\s"), "").trim()
            }
        }

        // 2. 금액 추출: "원" 혹은 ","가 포함된 숫자 중 가장 큰 값 혹은 "합계", "금액" 키워드 주변
        var amount = 0
        val amountRegex = Regex("([0-9,]{3,})")
        val matches = amountRegex.findAll(text)
        
        val possibleAmounts = matches.map { 
            it.value.replace(",", "").toIntOrNull() ?: 0 
        }.filter { it > 0 }.toList()

        if (possibleAmounts.isNotEmpty()) {
            // 합계(Total) 키워드 근처의 숫자가 있을 확률이 높지만, 일단 가장 큰 값을 합계로 추정
            amount = possibleAmounts.maxOrNull() ?: 0
        }

        return ParsedReceipt(
            merchantName = merchantName.take(20), // 너무 길면 자름
            amount = amount
        )
    }
}
