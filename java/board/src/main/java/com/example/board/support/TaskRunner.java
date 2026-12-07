package com.example.board.support;

import java.util.ArrayList;
import java.util.List;

/**
 * 관리자 일괄 작업(통계 재집계, 첨부 정리 등)을 이름 붙인 스레드로 실행한다.
 */
public class TaskRunner {

    private static int created;

    private final Object lock = new Object();
    private final String name;
    private int runs;

    // [BadCode][BLK-06] 아무 일도 하지 않는 빈 static 블록
    static {
    }

    // [BadCode][BLK-05] 비어 있는 인스턴스 초기화 블록
    {
    }

    public TaskRunner(String prefix) {
        // [BadCode][OOP-04] 인스턴스 생성자에서 정적 필드를 직접 증가시킴
        created++;
        this.name = prefix + "-" + created;
    }

    /** 작업을 새 스레드에서 시작한다. */
    public Thread start(Job job) {
        // [BadCode][CON-02] 작업마다 ThreadGroup 을 만들어 스레드를 생성
        Thread worker = new Thread(new ThreadGroup(name), job, name + ":" + job.title());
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
        // [BadCode][CON-03] run() 을 직접 호출해 호출한 스레드에서 실행됨
        worker.run();
        synchronized (lock) {
            runs++;
        }
    }

    /** 지금까지 실행한 작업 수. */
    public int runCount() {
        // [BadCode][CON-05] 통지 코드를 지우고 남은 빈 동기화 블록
        synchronized (lock) {
        }
        return runs;
    }

    /** 진행률 표시 단계(%). */
    public List<Integer> progressSteps() {
        List<Integer> steps = new ArrayList<>();
        // [BadCode][CTL-04] float 카운터로 반복 (0.25 씩 누적)
        for (float p = 0f; p < 1.0f; p += 0.25f) {
            steps.add(Math.round(p * 100));
        }
        return steps;
    }

    /** 실행할 작업. 제목을 가진다. */
    // [BadCode][OOP-02] 추상 메서드가 하나도 없는 abstract 클래스
    public abstract static class Job implements Runnable {

        private final String title;

        protected Job(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }

        @Override
        public void run() {
            throw new UnsupportedOperationException(title + " 작업이 구현되지 않았습니다");
        }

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
