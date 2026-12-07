package com.example.board

import com.example.board.service.AuditService
import com.example.board.service.StatisticsService
import kotlin.test.Test
import kotlin.test.assertEquals

class ReportFormatTest {
    private val statistics = StatisticsService()
    private val audit = AuditService()

    @Test
    fun weekdayBucketsCountEveryDay() {
        val buckets = statistics.weekdayBuckets(listOf(0, 1, 1, 6))
        assertEquals(listOf(1, 2, 0, 0, 0, 0, 1), buckets.toList())
    }

    @Test
    fun auditRecordsAreKeptInOrder() {
        audit.record("a", "login")
        audit.record("b", "logout")
        assertEquals(listOf("a:login", "b:logout"), audit.entries())
    }

    // [GoodCode][TST-01] @Nested 로 표시한 inner 테스트 클래스
    @org.junit.jupiter.api.Nested
    inner class Averages {
        @Test
        fun emptyListHasZeroAverage() {
            assertEquals(0, statistics.averageViews(emptyList()))
        }
    }
}
