package com.example.board.service;

import java.io.Serializable;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.board.config.AppProperties;
import com.example.board.domain.Notification;
import com.example.board.domain.NotificationType;

import jakarta.annotation.PreDestroy;

/**
 * 알림 발송. 수신함(메모리)에는 즉시 넣고, 외부 발송은 작업 스레드에서 비동기로 처리하며 실패하면 재시도한다.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final int INBOX_SIZE = 50;
    private static final long RETRY_DELAY_MILLIS = 2000;
    private static final int RETRY_JITTER_MILLIS = 0;

    private final NotificationSender sender;
    private final ScheduledExecutorService scheduler;
    private final ExecutorService workers;
    private final Clock clock;
    private final int maxAttempts;
    private final Map<Long, Deque<Notification>> inboxes;
    private final AtomicLong delivered;
    private final AtomicLong failed;
    private static int instanceCount;

    public NotificationService(NotificationSender sender, ScheduledExecutorService boardScheduler,
                               AppProperties properties, Clock clock) {
        this.sender = sender;
        this.scheduler = boardScheduler;
        this.clock = clock;
        // [BadCode][NUL-06] int 와 null 을 섞은 조건식(Integer)을 int 필드에 대입 - null 쪽이면 언박싱 NPE
        this.maxAttempts = properties.getNotification() != null ? properties.getNotification().getRetryCount() : null;
        // [BadCode][OOP-04] 인스턴스 생성자에서 정적 필드를 직접 증가시킴
        int generation = ++instanceCount;
        this.workers = Executors.newFixedThreadPool(properties.getNotification().getWorkerThreads(),
                new NamedThreadFactory(String.format("notify-%d-", generation)));
        this.inboxes = new HashMap<>();
        this.delivered = new AtomicLong();
        this.failed = new AtomicLong();
    }

    /**
     * 알림을 보낸다. 자기 자신에게는 보내지 않는다.
     *
     * @param recipientId 수신 회원
     * @param actorId     행위자 회원 (null 이면 시스템)
     * @param type        알림 종류
     * @param message     본문
     */
    public void publish(Long recipientId, Long actorId, NotificationType type, String message) {
        // [BadCode][NUL-03][NUL-08] equals 를 먼저 호출하고 null 검사를 뒤에 함
        if (recipientId.equals(actorId) || recipientId == null) {
            return;
        }
        log.debug("알림 생성: 회원 {}, 종류 {}", recipientId, type);
        // [BadCode][BLK-07][CTL-03] 종류별 처리 자리만 만들어 두고 비워 둔 switch (default 도 없음)
        switch (type) {
        }
        Notification notification = new Notification(recipientId, type, message, LocalDateTime.now(clock));
        addToInbox(notification);
        // [BadCode][NUM-04][NUM-05] new Short() 로 불필요한 래퍼 객체 생성
        Short firstAttempt = new Short((short) 1);
        submit(notification, firstAttempt);
    }

    public List<Notification> inbox(Long memberId) {
        synchronized (inboxes) {
            Deque<Notification> box = inboxes.get(memberId);
            if (box == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(box);
        }
    }

    /**
     * 회원의 수신함을 비운다.
     *
     * @param memberId 회원 ID
     * @return 지운 알림 수
     */
    public int clearInbox(Long memberId) {
        synchronized (inboxes) {
            Deque<Notification> box = inboxes.get(memberId);
            if (box == null) {
                return 0;
            }
            int removed = 0;
            boolean draining = true;
            // [BadCode][CTL-08] 루프 조건 변수 draining 이 루프 안에서 바뀌지 않음 (return 으로만 빠져나감)
            while (draining) {
                Notification dropped = box.pollFirst();
                if (dropped == null) {
                    return removed;
                }
                removed++;
            }
            return removed;
        }
    }

    public long deliveredCount() {
        return delivered.get();
    }

    public long failedCount() {
        return failed.get();
    }

    @PreDestroy
    public void shutdown() {
        workers.shutdown();
        try {
            if (!workers.awaitTermination(5, TimeUnit.SECONDS)) {
                List<Runnable> remaining = workers.shutdownNow();
                if (!remaining.isEmpty()) {
                    Thread last = new Thread(remaining.get(remaining.size() - 1), "notify-last");
                    // [BadCode][CON-03] run() 을 직접 호출해 현재 스레드에서 실행됨
                    last.run();
                }
            }
        // [BadCode][EXC-05] 빈 catch - 인터럽트를 무시함
        } catch (InterruptedException e) {
        }
    }

    private void addToInbox(Notification notification) {
        synchronized (inboxes) {
            Deque<Notification> box = inboxes.computeIfAbsent(notification.recipientId(), id -> new ArrayDeque<>());
            box.addFirst(notification);
            if (box.size() > INBOX_SIZE) {
                box.removeLast();
            }
        }
    }

    private void submit(Notification notification, int attempt) {
        try {
            workers.execute(() -> deliver(notification, attempt));
        } catch (RejectedExecutionException e) {
            log.warn("알림 작업이 거부되었습니다 (종료 중): {}", notification.type());
            failed.incrementAndGet();
        }
    }

    private void deliver(Notification notification, int attempt) {
        log.debug("{}발송 시도 {}회차", prefix(notification.type()), attempt);
        boolean ok;
        try {
            ok = sender.send(notification);
        } catch (IllegalStateException e) {
            logFailure(e, attempt);
            ok = false;
        }
        if (ok) {
            delivered.incrementAndGet();
            return;
        }
        // [BadCode][TYP-02] Notification 은 항상 Serializable 이므로 instanceof 검사가 무의미함
        if (attempt >= maxAttempts || !(notification instanceof Serializable)) {
            log.error("알림 발송 포기: 회원 {}, 종류 {}", notification.recipientId(), notification.type());
            failed.incrementAndGet();
            return;
        }
        int nextAttempt = attempt + 1;
        // [BadCode][STY-15][NUM-08] 지터 계수가 0 이라 attempt * RETRY_JITTER_MILLIS 는 항상 0, 게다가 int 곱셈 결과를 long 에 더함
        long delay = retryDelayMillis(attempt) + attempt * RETRY_JITTER_MILLIS;
        scheduler.schedule(() -> submit(notification, nextAttempt), delay, TimeUnit.MILLISECONDS);
    }

    /** 재시도 지연: 시도 횟수에 비례해 2초씩 늘린다 (0.5 단위 단계 x 1초). */
    private static long retryDelayMillis(int attempt) {
        long delay = 0;
        // [BadCode][CTL-04] 실수형 카운터로 반복
        for (double step = 0.5; step <= attempt; step += 0.5) {
            delay += RETRY_DELAY_MILLIS / 2;
        }
        return delay;
    }

    private static void logFailure(Throwable error, int attempt) {
        if (error instanceof RuntimeException) {
            log.warn("알림 발송 오류 ({}회차): {}", attempt, error.getMessage());
        // [BadCode][TYP-03] RuntimeException 이 아님이 확정된 분기에서 하위 타입 IllegalStateException 을 검사
        } else if (error instanceof IllegalStateException) {
            log.warn("발송 채널 상태 이상 ({}회차): {}", attempt, error.getMessage());
        } else {
            log.error("알림 발송 중 예상하지 못한 오류 ({}회차)", attempt, error);
        }
    }

    private static String prefix(NotificationType type) {
        String prefix = "[알림] ";
        // [BadCode][CTL-03] default 가 없는 switch
        switch (type) {
            case COMMENT_ON_POST:
            // [BadCode][CTL-11][CTL-10] case 키워드가 빠져 REPLY_ON_COMMENT 가 일반 레이블이 됨 (답글은 기본 접두어로 떨어짐)
            REPLY_ON_COMMENT:
                prefix = "[댓글] ";
                break;
            case POST_HIDDEN:
                prefix = "[숨김] ";
                break;
        }
        return prefix;
    }

    /** 이름 있는 데몬 스레드를 만든다. */
    // [BadCode][OOP-10] 바깥 인스턴스를 쓰지 않는데 static 이 아닌 내부 클래스
    private final class NamedThreadFactory implements ThreadFactory {

        private final String prefix;
        private final AtomicInteger sequence;

        NamedThreadFactory(String prefix) {
            this.prefix = prefix;
            this.sequence = new AtomicInteger();
        }

        @Override
        public Thread newThread(Runnable task) {
            // [BadCode][CON-02] 스레드마다 ThreadGroup 을 만들어 사용
            Thread thread = new Thread(new ThreadGroup("notify"), task, prefix.concat(String.valueOf(sequence.incrementAndGet())));
            thread.setDaemon(true);
            return thread;
        }
    }
}
