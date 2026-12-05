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
    private final String channelName;
    private final int batchSize;
    private volatile Instant lastSentAt;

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
    // [GoodCode][CON-14] volatile 필드라 getter 도 동기화 없이 최신 값을 읽는다
    public Instant getLastSentAt() {
        return lastSentAt;
    }

    // [GoodCode][CON-04] 메서드 레벨 synchronized 대신 volatile 필드에 기록
    public void setLastSentAt(Instant lastSentAt) {
        this.lastSentAt = lastSentAt;
    }

    /** 발송 건수를 0 으로 되돌린다 (운영 점검용). */
    // [GoodCode][BLK-01] 메서드 본문에 실제 동작을 둔다
    public void reset() {
        sent.set(0);
    }
}
