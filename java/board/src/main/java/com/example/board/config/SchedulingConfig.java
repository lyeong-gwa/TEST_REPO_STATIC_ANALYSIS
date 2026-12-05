package com.example.board.config;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 스케줄링 설정. 통계 집계와 알림 재시도에 쓰는 전용 스케줄러를 등록한다.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {

    // [GoodCode][OOP-05] 상수는 static final 로 선언
    private static final int MIN_SCHEDULER_THREADS = 1;

    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService boardScheduler(AppProperties properties) {
        int threads = Math.max(MIN_SCHEDULER_THREADS, properties.getNotification().getWorkerThreads());
        // [GoodCode][CON-02] ThreadGroup 없이 이름만 붙이는 ThreadFactory, 관리는 ExecutorService 에 맡긴다
        ThreadFactory factory = task -> new Thread(task, "board-scheduler");
        // [GoodCode][CON-08] 설정값(최소 1) 만큼 코어 스레드를 둔다
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(threads, factory);
        // [GoodCode][API-16] 표준 API(setRemoveOnCancelPolicy)만 쓰고 JDK 내부 API(sun.reflect) 는 쓰지 않는다
        executor.setRemoveOnCancelPolicy(true);
        return executor;
    }
}
