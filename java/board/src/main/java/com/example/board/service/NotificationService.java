package com.example.board.service;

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

    private final NotificationSender sender;
    private final ScheduledExecutorService scheduler;
    private final ExecutorService workers;
    private final Clock clock;
    private final int maxAttempts;
    private final Map<Long, Deque<Notification>> inboxes;
    private final AtomicLong delivered;
    private final AtomicLong failed;

    public NotificationService(NotificationSender sender, ScheduledExecutorService boardScheduler,
                               AppProperties properties, Clock clock) {
        this.sender = sender;
        this.scheduler = boardScheduler;
        this.clock = clock;
        // [GoodCode][NUL-06] null 이 섞이지 않은 원시 int 값을 대입
        this.maxAttempts = properties.getNotification().getRetryCount();
        // [GoodCode][OOP-04] 정적 카운터 없이 인스턴스 값만으로 스레드 이름 접두어를 정한다
        this.workers = Executors.newFixedThreadPool(properties.getNotification().getWorkerThreads(),
                new NamedThreadFactory("notify-"));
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
        // [GoodCode][NUL-03][NUL-08] null 검사를 먼저 하고 equals 를 호출한다
        if (recipientId == null || recipientId.equals(actorId)) {
            return;
        }
        // [GoodCode][BLK-07][CTL-03] 빈 switch(default 없음) 대신 알림 종류를 기록한다
        log.debug("알림 생성: 회원 {}, 종류 {}", recipientId, type);
        Notification notification = new Notification(recipientId, type, message, LocalDateTime.now(clock));
        addToInbox(notification);
        // [GoodCode][NUM-04][NUM-05] 래퍼 객체를 만들지 않고 원시 타입을 쓴다
        short firstAttempt = 1;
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
            // [GoodCode][CTL-08] 루프 안에서 바뀌는 값(pollFirst 결과)으로 종료 조건을 검사한다
            while (box.pollFirst() != null) {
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
                    // [GoodCode][CON-03] start() 로 별도 스레드에서 실행한다
                    last.start();
                }
            }
        // [GoodCode][EXC-05] 작업을 중단하고 인터럽트 상태를 복원한다
        } catch (InterruptedException e) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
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
        // [GoodCode][TYP-02] 항상 참인 타입 검사 없이 시도 횟수만 본다
        if (attempt >= maxAttempts) {
            log.error("알림 발송 포기: 회원 {}, 종류 {}", notification.recipientId(), notification.type());
            failed.incrementAndGet();
            return;
        }
        int nextAttempt = attempt + 1;
        // [GoodCode][STY-15][NUM-08] 항상 0 인 지터 항(과 그 int 곱셈) 없이 지연 시간만 계산
        long delay = retryDelayMillis(attempt);
        scheduler.schedule(() -> submit(notification, nextAttempt), delay, TimeUnit.MILLISECONDS);
    }

    /** 재시도 지연: 시도 횟수에 비례해 2초씩 늘린다 (0.5 단위 단계 x 1초). */
    private static long retryDelayMillis(int attempt) {
        long delay = 0;
        // [GoodCode][CTL-04] 정수 카운터로 반복한다
        for (int step = 1; step <= attempt * 2; step++) {
            delay += RETRY_DELAY_MILLIS / 2;
        }
        return delay;
    }

    private static void logFailure(Throwable error, int attempt) {
        // [GoodCode][TYP-03] 하위 타입(IllegalStateException)을 먼저 검사한다
        if (error instanceof IllegalStateException) {
            log.warn("발송 채널 상태 이상 ({}회차): {}", attempt, error.getMessage());
        } else if (error instanceof RuntimeException) {
            log.warn("알림 발송 오류 ({}회차): {}", attempt, error.getMessage());
        } else {
            log.error("알림 발송 중 예상하지 못한 오류 ({}회차)", attempt, error);
        }
    }

    private static String prefix(NotificationType type) {
        String prefix;
        // [GoodCode][CTL-03] default 를 포함한 switch
        switch (type) {
            case COMMENT_ON_POST:
            // [GoodCode][CTL-11][CTL-10] 두 값을 모두 case 레이블로 묶는다 (switch 안에 일반 레이블 없음)
            case REPLY_ON_COMMENT:
                prefix = "[댓글] ";
                break;
            case POST_HIDDEN:
                prefix = "[숨김] ";
                break;
            default:
                prefix = "[알림] ";
                break;
        }
        return prefix;
    }

    /** 이름 있는 데몬 스레드를 만든다. */
    // [GoodCode][OOP-10] 바깥 인스턴스를 쓰지 않으므로 static 중첩 클래스
    private static final class NamedThreadFactory implements ThreadFactory {

        private final String prefix;
        private final AtomicInteger sequence;

        NamedThreadFactory(String prefix) {
            this.prefix = prefix;
            this.sequence = new AtomicInteger();
        }

        @Override
        public Thread newThread(Runnable task) {
            // [GoodCode][CON-02] ThreadGroup 없이 스레드를 만든다 (관리는 ExecutorService 가 담당)
            Thread thread = new Thread(task, prefix.concat(String.valueOf(sequence.incrementAndGet())));
            thread.setDaemon(true);
            return thread;
        }
    }
}
