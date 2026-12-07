package com.example.board.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * 북마크 모듈의 구 JUnit 4 테스트 (vintage 엔진으로 실행).
 */
public class LegacyBookmarkServiceTest {

    @Test
    // [BadCode][TST-02] BookmarkNotifier 의 public 메서드(notifyAdded, channel)를 모두 스텁
    public void addsBookmarkAndNotifies() {
        BookmarkNotifier notifier = Mockito.mock(BookmarkNotifier.class);
        when(notifier.notifyAdded(1L, 10L)).thenReturn(true);
        when(notifier.channel()).thenReturn("test");
        BookmarkService service = new BookmarkService(notifier);

        service.add(1L, 10L);

        assertEquals(1, service.bookmarksOf(1L).size());
        Mockito.verify(notifier).notifyAdded(1L, 10L);
    }
}
