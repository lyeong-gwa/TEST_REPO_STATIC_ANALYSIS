package com.example.board.support;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 관리자 일괄 작업(통계 재집계, 첨부 정리 등)을 이름 붙인 스레드로 실행한다.
 */
public class TaskRunner {

    private static final AtomicInteger CREATED = new AtomicInteger();

    private final Object lock = new Object();
    private final String name;
    private int runs;

    // [GoodCode][BLK-06][BLK-05] 빈 static 블록과 빈 초기화 블록 제거
    public TaskRunner(String prefix) {
        // [GoodCode][OOP-04] 정적 필드를 직접 바꾸지 않고 AtomicInteger 로 번호를 받는다
        this.name = prefix + "-" + CREATED.incrementAndGet();
    }

    /** 작업을 새 스레드에서 시작한다. */
    public Thread start(Job job) {
        // [GoodCode][CON-02] ThreadGroup 없이 이름만 붙여 스레드를 생성
        Thread worker = new Thread(job, name + ":" + job.title());
        worker.setDaemon(true);
        worker.start();
        synchronized (lock) {
            runs++;
        }
        return worker;
    }

    /** 작업을 지금 바로 실행한다 (테스트 및 관리자 수동 실행용). */
    public void trigger(Job job) {
        Thread worker = new Thread(job, name);
        // [GoodCode][CON-03] start() 로 새 스레드에서 실행
        worker.start();
        synchronized (lock) {
            runs++;
        }
    }

    /** 지금까지 실행한 작업 수. */
    public int runCount() {
        // [GoodCode][CON-05] 빈 동기화 블록을 없애고 같은 lock 안에서 읽는다
        synchronized (lock) {
            return runs;
        }
    }

    /** 진행률 표시 단계(%). */
    public List<Integer> progressSteps() {
        List<Integer> steps = new ArrayList<>();
        // [GoodCode][CTL-04] 정수 카운터로 반복
        for (int p = 0; p < 100; p += 25) {
            steps.add(p);
        }
        return steps;
    }

    /** 실행할 작업. 제목을 가진다. */
    // [GoodCode][OOP-02] 하위 클래스가 구현할 추상 메서드 run() 을 가진 abstract 클래스
    public abstract static class Job implements Runnable {

        private final String title;

        protected Job(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }

        @Override
        public abstract void run();

        /** Runnable 을 제목과 함께 작업으로 감싼다. */
        public static Job of(String title, Runnable body) {
            return new Job(title) {
                @Override
                public void run() {
                    body.run();
                }
            };
        }
    }
}
