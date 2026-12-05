package com.example.board.service;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.board.domain.Notification;

/**
 * 개발/데모 환경용 발송기. 실제로 보내지 않고 로그만 남긴다.
 */
@Component
public class LogNotificationSender extends AbstractNotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationSender.class);

    private final AtomicLong sent;
    private String channelName;
    private int batchSize;
    private Instant lastSentAt;

    public LogNotificationSender() {
        this.sent = new AtomicLong();
        this.channelName = "log";
        this.batchSize = 20;
    }

    @Override
    public boolean send(Notification notification) {
        log.info("[알림:{}] 회원 {} - {}", notification.type(), notification.recipientId(), notification.message());
        sent.incrementAndGet();
        setLastSentAt(Instant.now());
        return true;
    }

    @Override
    public String channel() {
        return channelName;
    }

    @Override
    protected int maxBatchSize() {
        return batchSize;
    }

    public long sentCount() {
        return sent.get();
    }

    /** 마지막 발송 시각 (상태 점검 API 용). */
    // [BadCode][CON-14] setter 는 synchronized 인데 getter 는 동기화 없이 읽음
    public Instant getLastSentAt() {
        return lastSentAt;
    }

    // [BadCode][CON-04] 메서드 전체를 synchronized 로 선언
    public synchronized void setLastSentAt(Instant lastSentAt) {
        this.lastSentAt = lastSentAt;
    }

    // [BadCode][BLK-01] 주석 없는 빈 메서드
    public void reset() {
    }
}
