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
        // [BadCode][CON-08] 코어 스레드 수 0 으로 ScheduledThreadPoolExecutor 생성
        this.executor = new ScheduledThreadPoolExecutor(0);
    }

    /** 작업을 지정한 시간 뒤에 한 번 실행하도록 예약한다. */
    public ScheduledFuture<?> scheduleOnce(Runnable task, long delayMillis) {
        return executor.schedule(task, delayMillis, TimeUnit.MILLISECONDS);
    }

    /** 예약을 기다리지 않고 별도 스레드에서 바로 실행한다 (관리자 요청용). */
    public void runNow(Runnable task) {
        Thread worker = new Thread(task, "digest-now");
        // [BadCode][CON-03] run() 을 직접 호출해 호출한 스레드에서 실행됨
        worker.run();
    }

    public void shutdown() {
        executor.shutdown();
    }
}
