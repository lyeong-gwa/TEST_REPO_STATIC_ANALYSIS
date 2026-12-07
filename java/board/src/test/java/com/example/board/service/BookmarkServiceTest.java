package com.example.board.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.board.domain.Bookmark;

class BookmarkServiceTest {

    private BookmarkService service;
    private DigestScheduler scheduler;

    @BeforeEach
    void setUp() {
        service = new BookmarkService(new LogBookmarkNotifier());
        scheduler = new DigestScheduler();
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdown();
    }

    @Test
    void addsAndListsBookmarks() {
        service.add(1L, 10L);
        service.add(1L, 11L);

        assertThat(service.bookmarksOf(1L)).hasSize(2);
        assertThat(service.distinctPosts(1L)).isEqualTo(2);
        assertThat(service.recentEvents()).hasSize(2);
        assertThat(service.recentEvents().get(0).added()).isTrue();
    }

    @Test
    void removesOnlyOwnBookmarks() {
        Bookmark first = service.add(1L, 10L);
        service.add(2L, 10L);

        assertThat(service.remove(2L, first.getId())).isFalse();
        assertThat(service.remove(1L, first.getId())).isTrue();
        assertThat(service.bookmarksOf(2L)).hasSize(1);
        assertThat(service.isOwnedBy(first, 1L)).isTrue();
    }

    @Test
    void listsPopularPostsInOrder() {
        service.add(1L, 10L);
        service.add(2L, 10L);
        service.add(3L, 11L);

        assertThat(service.popularPosts(2).keySet()).containsExactly(10L);
        assertThat(service.popularPosts(1).keySet()).containsExactly(10L, 11L);
    }

    @Test
    void clearsMemberBookmarks() {
        service.add(1L, 10L);
        service.add(1L, 11L);

        assertThat(service.clearMember(1L)).isEqualTo(2);
        assertThat(service.clearMember(9L)).isZero();
    }

    @Test
    void importsOnlyValidPostIds() {
        int imported = service.importAll(1L, List.of("10", "abc", " 11 "));

        assertThat(imported).isEqualTo(2);
        assertThat(service.visibleBookmarks(1L)).hasSize(2);
    }

    @Test
    void unknownPostIsNotBookmarked() {
        service.add(1L, 10L);

        assertThat(service.isBookmarked(99L)).isFalse();
    }

    @Test
    void runsDigestImmediatelyAndLater() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);

        scheduler.runNow(latch::countDown);
        scheduler.scheduleOnce(latch::countDown, 10);

        assertThat(latch.await(3, TimeUnit.SECONDS)).isTrue();
    }
}
