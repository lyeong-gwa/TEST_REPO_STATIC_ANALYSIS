package com.example.board.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.board.service.BookmarkStats;

class BookmarkSupportTest {

    @Test
    void countsTagsAndSkipsReserved() {
        TagCloud cloud = new TagCloud();
        cloud.add("Java");
        cloud.add(" java ");
        cloud.add("db");
        cloud.add("공지");
        cloud.add("");

        assertThat(cloud.weightOf("java")).isEqualTo(2);
        assertThat(cloud.totalWeight()).isEqualTo(3);
        assertThat(cloud.isReserved("공지")).isTrue();
    }

    @Test
    void normalizesTags() {
        assertThat(TagCloud.normalize("Spring--Boot")).isEqualTo("spring-boot");
        assertThat(TagCloud.normalize("a".repeat(30))).hasSize(20);
        assertThat(TagCloud.normalize(null)).isEmpty();
    }

    @Test
    void mapsWeightsToCloudSteps() {
        TagCloud cloud = new TagCloud();
        for (int i = 0; i < 8; i++) {
            cloud.add("java");
        }
        cloud.add("db");

        assertThat(cloud.fontStep(cloud.weightOf("java"))).isEqualTo(5);
        assertThat(cloud.cssClass(cloud.weightOf("java"))).isEqualTo("tag-5");
        assertThat(cloud.cssClass(null)).isEqualTo("tag-1");
        assertThat(cloud.cssClassOf("db")).isEqualTo("tag-1");
        assertThat(cloud.inRange("db", 1, 3)).isTrue();
        assertThat(cloud.inRange("db", 2, 3)).isFalse();
        assertThat(cloud.summaryKey()).isPositive();
    }

    @Test
    void listsTagsAboveThreshold() {
        TagCloud cloud = new TagCloud();
        cloud.add("java");
        cloud.add("java");
        cloud.add("db");

        List<String> names = new ArrayList<>();
        cloud.tagsAbove(2).forEach(names::add);

        assertThat(names).containsExactly("java");
    }

    @Test
    void keepsRecentTagsWithinCapacity() {
        RecentTags recent = new RecentTags(2);
        recent.touch("a");
        recent.touch("b");
        recent.touch("c");

        assertThat(recent.count()).isEqualTo(2);
        assertThat(recent.tags()).containsExactly("b", "c");
    }

    @Test
    void walksDayRange() {
        int days = 0;
        LocalDate last = null;
        for (LocalDate day : new DayRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3))) {
            days++;
            last = day;
        }

        assertThat(days).isEqualTo(3);
        assertThat(last).isEqualTo(LocalDate.of(2026, 12, 3));
    }

    @Test
    void limitsExportSize() throws IOException {
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        try (OutputStream out = ExportStreams.limited(sink, 4)) {
            out.write(new byte[] {1, 2, 3});
            assertThatThrownBy(() -> out.write(new byte[] {4, 5, 6})).isInstanceOf(IOException.class);
        }

        assertThat(sink.size()).isBetween(3, 4);
    }

    @Test
    void nonClosingStreamKeepsTargetOpen() throws IOException {
        boolean[] closed = new boolean[1];
        ByteArrayOutputStream sink = new ByteArrayOutputStream() {
            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        OutputStream out = ExportStreams.nonClosing(sink);
        out.write(65);
        out.close();

        assertThat(closed[0]).isFalse();
        assertThat(sink.toString()).isEqualTo("A");
    }

    @Test
    void enforcesDailyLimit() {
        BookmarkStats stats = new BookmarkStats(2);

        assertThat(stats.tryAdd()).isTrue();
        assertThat(stats.tryAdd()).isTrue();
        assertThat(stats.tryAdd()).isFalse();
        stats.recordRemoval();
        assertThat(stats.active()).isEqualTo(1);
        assertThat(stats.remaining()).isEqualTo(1);
    }
}
