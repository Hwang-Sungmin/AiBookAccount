package com.sungmin.ai.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun formatToMonthYear(timestamp: Long): String {
        return SimpleDateFormat("yyyy년 MM월", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatToDate(timestamp: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, target) -> "오늘"
            isYesterday(now, target) -> "어제"
            else -> SimpleDateFormat("MM월 dd일 (E)", Locale.getDefault()).format(Date(timestamp))
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, target: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(yesterday, target)
    }
}
