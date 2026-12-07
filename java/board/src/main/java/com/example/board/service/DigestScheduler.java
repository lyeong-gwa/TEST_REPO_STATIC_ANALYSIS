package com.example.board.service;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 관심 게시글 요약(다이제스트) 발송 작업을 예약한다.
 */
public class DigestScheduler {

    private final ScheduledThreadPoolExecutor executor;

    public DigestScheduler() {
        // [GoodCode][CON-08] 코어 스레드 수를 1 이상으로 지정
        this.executor = new ScheduledThreadPoolExecutor(1);
    }

    /** 작업을 지정한 시간 뒤에 한 번 실행하도록 예약한다. */
    public ScheduledFuture<?> scheduleOnce(Runnable task, long delayMillis) {
        return executor.schedule(task, delayMillis, TimeUnit.MILLISECONDS);
    }

    /** 예약을 기다리지 않고 별도 스레드에서 바로 실행한다 (관리자 요청용). */
    public void runNow(Runnable task) {
        Thread worker = new Thread(task, "digest-now");
        // [GoodCode][CON-03] start() 로 새 스레드에서 실행
        worker.start();
    }

    public void shutdown() {
        executor.shutdown();
    }
}
