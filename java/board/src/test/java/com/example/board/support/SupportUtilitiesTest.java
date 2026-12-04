package com.example.board.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

class SupportUtilitiesTest {

    @Test
    void stripsScriptAndTags() {
        assertThat(HtmlSanitizer.stripTags("<p>안녕<script>alert(1)</script></p>")).isEqualTo("안녕");
        assertThat(HtmlSanitizer.escape("<a href=\"x\">")).isEqualTo("&lt;a href=&quot;x&quot;&gt;");
    }

    @Test
    void highlightsKeywordIgnoringCase() {
        KeywordHighlighter highlighter = new KeywordHighlighter("spring");

        assertThat(highlighter.highlight("Spring 과 spring")).isEqualTo("<mark>Spring</mark> 과 <mark>spring</mark>");
        assertThat(highlighter.countMatches("SPRING spring")).isEqualTo(2);
    }

    @Test
    void relativeTime() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 4, 12, 0);

        assertThat(DateUtils.relative(now.minusSeconds(10), now)).isEqualTo("방금 전");
        assertThat(DateUtils.relative(now.minusMinutes(5), now)).isEqualTo("5분 전");
        assertThat(DateUtils.relative(now.minusHours(3), now)).isEqualTo("3시간 전");
        assertThat(DateUtils.relative(now.minusDays(2), now)).isEqualTo("2026-12-02");
    }

    @Test
    void parsesCompactDate() {
        assertThat(DateUtils.parseCompactDate("20261204")).contains(LocalDate.of(2026, 12, 4));
        assertThat(DateUtils.parseCompactDate("2026120X")).isEmpty();
        assertThat(DateUtils.parseCompactDate("20261332")).isEmpty();
    }

    @Test
    void hashesPasswords() {
        PasswordHasher hasher = new PasswordHasher("board-salt");
        String hash = hasher.hash("user1234!");

        assertThat(hash).hasSize(64);
        assertThat(hasher.matches("user1234!", hash)).isTrue();
        assertThat(hasher.matches("wrong", hash)).isFalse();
    }

    @Test
    void fileNameHelpers() {
        assertThat(FileNames.extension("report.final.PDF")).contains("PDF");
        assertThat(FileNames.hasAllowedExtension("a.PDF", List.of("pdf", "txt"))).isTrue();
        assertThat(FileNames.hasAllowedExtension("a.exe", List.of("pdf", "txt"))).isFalse();
        assertThat(FileNames.sanitize("../../etc/passwd")).isEqualTo("passwd");
        assertThat(FileNames.storedName("photo.png")).endsWith(".png");
    }

    @Test
    void countsBytesAndWritesCsv() {
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        try (CountingOutputStream counting = new CountingOutputStream(sink)) {
            counting.write('A');
            counting.write(new byte[] {1, 2, 3}, 0, 3);
            assertThat(counting.getCount()).isEqualTo(4);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        StringWriter out = new StringWriter();
        CsvWriter csv = new CsvWriter(out);
        try {
            csv.writeRow(List.of("1", "제목, 쉼표", "따옴표\"포함"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        assertThat(out.toString()).isEqualTo("1,\"제목, 쉼표\",\"따옴표\"\"포함\"\r\n");
        assertThat(csv.getRows()).isEqualTo(1);
    }

    @Test
    void rateLimiterBlocksAfterLimitAndResets() {
        RequestRateLimiter limiter = new RequestRateLimiter(2, 1000L);

        assertThat(limiter.tryAcquire("k", 0L)).isTrue();
        assertThat(limiter.tryAcquire("k", 10L)).isTrue();
        assertThat(limiter.tryAcquire("k", 20L)).isFalse();
        assertThat(limiter.tryAcquire("k", 1500L)).isTrue();
        assertThat(limiter.evictExpired(5000L)).isEqualTo(1);
        assertThat(limiter.trackedKeys()).isZero();
    }

    @Test
    void lruCacheEvictsEldest() {
        LruCache<Long, String> cache = new LruCache<>(2);
        cache.put(1L, "a");
        cache.put(2L, "b");
        cache.get(1L);
        cache.put(3L, "c");

        assertThat(cache.get(2L)).isEmpty();
        assertThat(cache.get(1L)).contains("a");
        assertThat(cache.currentSize()).isEqualTo(2);
        assertThat(cache.hitRatio()).isGreaterThan(0.0);
    }
}
