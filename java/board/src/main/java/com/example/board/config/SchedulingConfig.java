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

    // [BadCode][OOP-05] 상수를 static 없이 final 인스턴스 필드로 선언
    private final int minSchedulerThreads = 1;

    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService boardScheduler(AppProperties properties) {
        int threads = Math.max(minSchedulerThreads, properties.getNotification().getWorkerThreads());
        // [BadCode][CON-02] 스케줄러 스레드를 ThreadGroup 에 묶어 생성
        ThreadFactory factory = task -> new Thread(new ThreadGroup("board-scheduler"), task, "board-scheduler");
        // [BadCode][CON-08] 코어 스레드 수 0 으로 ScheduledThreadPoolExecutor 생성 (최대 크기는 무시됨)
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(0, factory);
        executor.setMaximumPoolSize(threads);
        executor.setRemoveOnCancelPolicy(true);
        // [BadCode][API-16] 구 배포본의 작업 객체 복원 코드가 쓰던 JDK 내부 API sun.reflect.ReflectionFactory 를 기동 때 미리 초기화
        sun.reflect.ReflectionFactory.getReflectionFactory();
        return executor;
    }
}
