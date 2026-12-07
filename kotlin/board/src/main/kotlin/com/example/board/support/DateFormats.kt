package com.example.board.support

import java.text.SimpleDateFormat
import java.util.Date

object DateFormats {
    fun postDate(date: Date): String {
        // [BadCode][STR-16] 주 기준 연도(YYYY) 패턴 사용
        val format = SimpleDateFormat("YYYY-MM-dd")
        return format.format(date)
    }

    fun fileStamp(date: Date): String {
        // [BadCode][STR-16] 주 기준 연도(YYYY) 패턴 사용
        val format = SimpleDateFormat("YYYYMMdd_HHmm")
        return format.format(date)
    }

    fun reportMonth(date: Date): String {
        // [BadCode][STR-16] 주 기준 연도(YYYY) 패턴 사용
        val format = SimpleDateFormat("YYYY-MM")
        return format.format(date)
    }
}
