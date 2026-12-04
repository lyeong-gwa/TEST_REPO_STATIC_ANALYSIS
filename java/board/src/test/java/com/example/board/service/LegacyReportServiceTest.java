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
    // [BadCode][TST-02] StatisticsService 의 public 메서드를 전부 스텁 (테스트 범위가 지나치게 넓음)
    public void monthlySummaryShowsBusiestDay() {
        StatisticsService statistics = Mockito.mock(StatisticsService.class);
        PostService posts = Mockito.mock(PostService.class);
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        when(statistics.dailyPosts(from, to)).thenReturn(List.of(
                new DailyCount(from, 2), new DailyCount(from.plusDays(1), 5), new DailyCount(from.plusDays(2), 1)));
        when(statistics.totalViews()).thenReturn(207L);
        when(statistics.postsByCategory()).thenReturn(Map.of("FREE", 2L));
        when(statistics.topWriter()).thenReturn("김철수");
        when(statistics.tagUsage()).thenReturn(Map.of("java", 3));
        when(statistics.topCommenters()).thenReturn(Map.of("이영희", 4));
        when(statistics.snapshot()).thenReturn(new StatisticsSnapshot(Map.of("FREE", 2L), 207L, "김철수",
                Map.of("이영희", 4), Map.of("java", 3)));
        ReportService service = new ReportService(posts, statistics, new AppProperties(), Clock.systemDefaultZone());

        String text = service.monthlySummary(YearMonth.of(2026, 11));

        assertTrue(text.contains("신규 게시글: 8건"));
        assertTrue(text.contains("2026-11-02 (5건)"));
        assertTrue(text.contains("누적 조회수: 207"));
        assertTrue(text.contains("FREE: 2건"));
    }
}
