package com.example.board.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "board.upload.directory=target/test-uploads")
class StatisticsDaoTest {

    @Autowired
    private StatisticsDao statisticsDao;

    @Test
    void countsPublishedPostsByCategory() {
        Map<String, Long> counts = statisticsDao.countPostsByCategory();

        assertThat(counts).containsKeys("NOTICE", "FREE", "QNA", "ARCHIVE");
        assertThat(counts.get("ARCHIVE")).isZero();
        assertThat(counts.get("NOTICE")).isGreaterThanOrEqualTo(1L);
    }

    @Test
    void sumsViews() {
        assertThat(statisticsDao.totalViewCount()).isGreaterThanOrEqualTo(207L);
    }

    @Test
    void countsDailyPosts() {
        List<DailyCount> rows = statisticsDao.dailyPostCounts(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1));

        assertThat(rows).extracting(DailyCount::day).contains(LocalDate.of(2026, 11, 10));
    }

    @Test
    void findsTopWriterAndCommenters() {
        assertThat(statisticsDao.topWriterLoginId()).isPresent();
        assertThat(statisticsDao.commentCountByMember(5)).isNotEmpty();
    }
}
