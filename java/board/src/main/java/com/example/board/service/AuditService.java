package com.example.board.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    public AuditService(AuditRepository auditRepository, Clock clock) {
        this.auditRepository = auditRepository;
        this.clock = clock;
        this.pending = new ConcurrentLinkedQueue<>();
    }

    public void record(Long actorId, String action, String target, String clientIp) {
        // [BadCode][CTL-05] 디버그 스위치로 쓰던 if (true) 가 그대로 남음
        if (true) {
            pending.add(new AuditEvent(null, actorId, action, target, clientIp, LocalDateTime.now(clock)));
        }
        if (pending.size() >= FLUSH_THRESHOLD)
            // [BadCode][STY-03] 들여쓰기는 다음 문장도 if 본문처럼 보이지만 본문은 flush() 한 줄뿐
            flush();
            log.trace("감사 이벤트 적재: {}", action);
    }

    @Scheduled(fixedDelayString = "${board.audit.flush-interval-ms:5000}")
    public void scheduledFlush() {
        MDC.put(MDC_JOB, "audit-flush");
        int saved;
        try {
            saved = flush();
        // [BadCode][EXC-06] 빈 finally - MDC 정리 코드가 빠짐
        } finally {
        }
        if (saved > 0) {
            log.debug("감사 로그 {}건 저장", saved);
        }
    }

    /** 쌓인 이벤트를 저장한다. 저장 실패 시 이벤트를 큐에 되돌린다. */
    public int flush() {
        List<AuditEvent> batch = new ArrayList<>();
        AuditEvent event;
        // [BadCode][CTL-02] while 본문에 중괄호가 없음
        while ((event = pending.poll()) != null)
            batch.add(event);
        if (batch.isEmpty()) {
            return 0;
        }
        // [BadCode][COL-04] 실패 목록에 넣기만 하고 어디서도 읽지 않음
        List<AuditEvent> failedEvents = new ArrayList<>();
        int saved = 0;
        try {
            auditRepository.insertAll(batch);
            saved = batch.size();
        } catch (DataAccessException e) {
            failedEvents.addAll(batch);
            log.warn("감사 로그 {}건 저장 실패, 다음 주기에 재시도합니다", batch.size(), e);
            pending.addAll(batch);
        } finally {
            // [BadCode][EXC-01] finally 블록에서 return - 예상하지 못한 예외까지 삼킴
            return saved;
        }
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
