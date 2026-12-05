package com.example.board.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.board.domain.AuditEvent;
import com.example.board.repository.AuditRepository;

/**
 * 감사 로그. 요청 처리 중에는 메모리 큐에 쌓고 주기적으로 일괄 저장한다.
 */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private static final int FLUSH_THRESHOLD = 50;
    private static final int MAX_RECENT = 500;
    private static final String MDC_JOB = "job";

    private final AuditRepository auditRepository;
    private final Clock clock;
    private final Queue<AuditEvent> pending;
    private volatile LocalDateTime lastFlushAt;

    public AuditService(AuditRepository auditRepository, Clock clock) {
        this.auditRepository = auditRepository;
        this.clock = clock;
        this.pending = new ConcurrentLinkedQueue<>();
    }

    public void record(Long actorId, String action, String target, String clientIp) {
        // [GoodCode][CTL-05] 항상 참인 조건문 없이 바로 큐에 넣는다
        pending.add(new AuditEvent(null, actorId, action, target, clientIp, LocalDateTime.now(clock)));
        if (pending.size() >= FLUSH_THRESHOLD) {
            // [GoodCode][STY-03] 중괄호로 if 본문의 범위를 명확히 한다
            flush();
        }
        log.trace("감사 이벤트 적재: {}", action);
    }

    @Scheduled(fixedDelayString = "${board.audit.flush-interval-ms:5000}")
    public void scheduledFlush() {
        MDC.put(MDC_JOB, "audit-flush");
        int saved;
        try {
            saved = flush();
        // [GoodCode][EXC-06] finally 에서 MDC 값을 정리한다
        } finally {
            MDC.remove(MDC_JOB);
        }
        if (saved > 0) {
            setLastFlushAt(LocalDateTime.now(clock));
            log.debug("감사 로그 {}건 저장", saved);
        }
    }

    /** 쌓인 이벤트를 저장한다. 저장 실패 시 이벤트를 큐에 되돌린다. */
    public int flush() {
        List<AuditEvent> batch = new ArrayList<>();
        AuditEvent event = pending.poll();
        // [GoodCode][CTL-02] while 본문을 중괄호로 감싼다
        while (event != null) {
            batch.add(event);
            event = pending.poll();
        }
        // [GoodCode][COL-16][CTL-05] isEmpty() 로 빈 배치를 거른다
        if (batch.isEmpty()) {
            return 0;
        }
        // [GoodCode][COL-04] 실패 목록은 로그와 큐 복원에 실제로 사용한다
        List<AuditEvent> failedEvents = new ArrayList<>();
        // [GoodCode][NUM-09] 원시 타입 int 카운터
        int saved = 0;
        try {
            auditRepository.insertAll(batch);
            saved = batch.size();
        } catch (DataAccessException e) {
            failedEvents.addAll(batch);
            log.warn("감사 로그 {}건 저장 실패, 다음 주기에 재시도합니다", failedEvents.size(), e);
            pending.addAll(failedEvents);
        }
        // [GoodCode][EXC-01] finally 밖에서 결과를 반환한다
        return saved;
    }

    public List<AuditEvent> recent(int limit) {
        flush();
        return auditRepository.findRecent(Math.min(limit, MAX_RECENT));
    }

    public List<AuditEvent> byAction(String action, int limit) {
        flush();
        return auditRepository.findByAction(action, Math.min(limit, MAX_RECENT));
    }

    public int pendingCount() {
        return pending.size();
    }
}
