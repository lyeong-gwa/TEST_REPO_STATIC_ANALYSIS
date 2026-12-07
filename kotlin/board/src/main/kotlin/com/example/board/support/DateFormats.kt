package com.example.board.support

import java.text.SimpleDateFormat
import java.util.Date

object DateFormats {
    fun postDate(date: Date): String {
        // [GoodCode][STR-16] 달력 연도(yyyy) 패턴 사용
        val format = SimpleDateFormat("yyyy-MM-dd")
        return format.format(date)
    }

    fun fileStamp(date: Date): String {
        // [GoodCode][STR-16] 달력 연도(yyyy) 패턴 사용
        val format = SimpleDateFormat("yyyyMMdd_HHmm")
        return format.format(date)
    }

    fun reportMonth(date: Date): String {
        // [GoodCode][STR-16] 달력 연도(yyyy) 패턴 사용
        val format = SimpleDateFormat("yyyy-MM")
        return format.format(date)
    }
}
