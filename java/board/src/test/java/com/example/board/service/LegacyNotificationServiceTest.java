package com.example.board.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import org.junit.Test;
import org.mockito.Mockito;

import com.example.board.config.AppProperties;
import com.example.board.domain.Notification;
import com.example.board.domain.NotificationType;

/**
 * 알림 모듈의 구 JUnit 4 테스트 (vintage 엔진으로 실행).
 */
public class LegacyNotificationServiceTest {

    @Test
    // [BadCode][TST-02] NotificationSender 의 public 메서드(send, channel)를 모두 스텁
    public void deliversNotificationAndKeepsInbox() {
        NotificationSender sender = Mockito.mock(NotificationSender.class);
        when(sender.send(any(Notification.class))).thenReturn(true);
        when(sender.channel()).thenReturn("test");
        ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(1);
        NotificationService service = new NotificationService(sender, scheduler, new AppProperties(),
                Clock.systemDefaultZone());
        try {
            service.publish(2L, 3L, NotificationType.COMMENT_ON_POST, "새 댓글");

            verify(sender, timeout(2000)).send(any(Notification.class));
            List<Notification> inbox = service.inbox(2L);
            assertEquals(1, inbox.size());
            assertEquals("새 댓글", inbox.get(0).message());
        } finally {
            service.shutdown();
            scheduler.shutdownNow();
        }
    }

    @Test
    public void doesNotNotifySelf() {
        NotificationSender sender = Mockito.mock(NotificationSender.class);
        // [BadCode][CON-08] 코어 스레드 수 0 으로 ScheduledThreadPoolExecutor 생성
        ScheduledThreadPoolExecutor scheduler = new ScheduledThreadPoolExecutor(0);
        NotificationService service = new NotificationService(sender, scheduler, new AppProperties(),
                Clock.systemDefaultZone());
        try {
            service.publish(2L, 2L, NotificationType.COMMENT_ON_POST, "내 글에 내 댓글");

            assertTrue(service.inbox(2L).isEmpty());
        } finally {
            service.shutdown();
            scheduler.shutdownNow();
        }
    }
}
