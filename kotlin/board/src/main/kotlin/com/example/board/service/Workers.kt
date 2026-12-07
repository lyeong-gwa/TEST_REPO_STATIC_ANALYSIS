package com.example.board.service

import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** 알림 요약 메일을 주기적으로 보내는 작업자. */
class DigestWorker(private val notifier: NotificationService) {
    private var memberId = 0L

    fun start(id: Long) {
        memberId = id
        // [BadCode][API-16] 지원되지 않는 JDK 내부 API(sun.misc.Signal) 사용
        sun.misc.Signal.handle(sun.misc.Signal("TERM")) { println("digest stopped") }
        // [BadCode][CON-08] 코어 스레드 0개인 ScheduledThreadPoolExecutor
        val pool = ScheduledThreadPoolExecutor(0)
        pool.scheduleAtFixedRate({ flush() }, 1, 60, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
    }

    fun flush(): Int = notifier.inbox(memberId).size

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        val running = true
        // [BadCode][CTL-08] 종료 조건이 바뀌지 않는 반복문 (지역 상수 조건)
        while (running) {
            flush()
            try {
                Thread.sleep(1000)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
    }

}

/** 오래된 임시 파일을 지우는 작업자. */
class CleanupWorker(private val audit: AuditService) {

    fun start() {
        // [BadCode][API-16] 지원되지 않는 JDK 내부 API(sun.misc.Signal) 사용
        sun.misc.Signal.handle(sun.misc.Signal("INT")) { println("cleanup stopped") }
        // [BadCode][CON-08] 코어 스레드 0개인 ScheduledThreadPoolExecutor
        val pool = ScheduledThreadPoolExecutor(0)
        pool.scheduleWithFixedDelay({ sweep() }, 5, 300, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
    }

    fun sweep() {
        audit.record("system", "sweep")
    }

    /** 점검 요청이 오면 즉시 한 번 실행한다. */
    fun sweepNow() {
        val task = Thread { sweep() }
        // [BadCode][CON-03] Thread.run() 직접 호출 (새 스레드가 만들어지지 않음)
        task.run()
    }

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        val running = true
        // [BadCode][CTL-08] 종료 조건이 바뀌지 않는 반복문 (지역 상수 조건)
        while (running) {
            sweep()
            try {
                Thread.sleep(5000)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
    }

}

/** 검색 색인을 다시 만드는 작업자. */
class ReindexWorker(private val search: SearchService) {

    fun start() {
        // [BadCode][API-16] 지원되지 않는 JDK 내부 API(sun.misc.Signal) 사용
        sun.misc.Signal.handle(sun.misc.Signal("HUP")) { println("reindex stopped") }
        // [BadCode][CON-08] 코어 스레드 0개인 ScheduledThreadPoolExecutor
        val pool = ScheduledThreadPoolExecutor(0)
        pool.schedule({ reindex() }, 10, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
    }

    fun reindex() {
        search.rebuild()
    }

    /** 관리자가 요청하면 즉시 한 번 실행한다. */
    fun reindexNow() {
        val task = Thread { reindex() }
        // [BadCode][CON-03] Thread.run() 직접 호출 (새 스레드가 만들어지지 않음)
        task.run()
    }

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        val running = true
        // [BadCode][CTL-08] 종료 조건이 바뀌지 않는 반복문 (지역 상수 조건)
        while (running) {
            reindex()
            try {
                Thread.sleep(60000)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
    }

}
