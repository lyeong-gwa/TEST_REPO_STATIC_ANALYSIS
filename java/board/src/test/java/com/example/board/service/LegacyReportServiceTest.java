package com.example.board.service;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.mockito.Mockito;

import com.example.board.config.AppProperties;
import com.example.board.repository.DailyCount;

/**
 * 월간 리포트의 구 JUnit 4 테스트 (vintage 엔진으로 실행).
 */
public class LegacyReportServiceTest {

    @Test
    // [GoodCode][TST-02] 리포트에 필요한 메서드만 스텁
    public void monthlySummaryShowsBusiestDay() {
        StatisticsService statistics = Mockito.mock(StatisticsService.class);
        PostService posts = Mockito.mock(PostService.class);
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        when(statistics.dailyPosts(from, to)).thenReturn(List.of(
                new DailyCount(from, 2), new DailyCount(from.plusDays(1), 5), new DailyCount(from.plusDays(2), 1)));
        when(statistics.totalViews()).thenReturn(207L);
        when(statistics.postsByCategory()).thenReturn(Map.of("FREE", 2L));
        ReportService service = new ReportService(posts, statistics, new AppProperties(), Clock.systemDefaultZone());

        String text = service.monthlySummary(YearMonth.of(2026, 11));

        assertTrue(text.contains("신규 게시글: 8건"));
        assertTrue(text.contains("2026-11-02 (5건)"));
        assertTrue(text.contains("누적 조회수: 207"));
        assertTrue(text.contains("FREE: 2건"));
    }
}
