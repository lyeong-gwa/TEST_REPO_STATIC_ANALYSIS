package com.example.board.service;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.board.domain.Notification;

/**
 * 개발/데모 환경용 발송기. 실제로 보내지 않고 로그만 남긴다.
 */
@Component
public class LogNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationSender.class);

    private final AtomicLong sent;

    public LogNotificationSender() {
        this.sent = new AtomicLong();
    }

    @Override
    public boolean send(Notification notification) {
        log.info("[알림:{}] 회원 {} - {}", notification.type(), notification.recipientId(), notification.message());
        sent.incrementAndGet();
        return true;
    }

    @Override
    public String channel() {
        return "log";
    }

    public long sentCount() {
        return sent.get();
    }

    // [BadCode][BLK-01] 주석 없는 빈 메서드
    public void reset() {
    }
}
