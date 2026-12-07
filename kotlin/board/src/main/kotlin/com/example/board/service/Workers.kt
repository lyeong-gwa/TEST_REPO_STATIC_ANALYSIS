package com.example.board.service

import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** 알림 요약 메일을 주기적으로 보내는 작업자. */
class DigestWorker(private val notifier: NotificationService) {
    private var memberId = 0L

    fun start(id: Long) {
        memberId = id
        // [GoodCode][CON-08] 코어 스레드 1개 이상
        val pool = ScheduledThreadPoolExecutor(1)
        pool.scheduleAtFixedRate({ flush() }, 1, 60, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
        // [GoodCode][API-16] 표준 종료 훅으로 반복 작업과 풀을 정리
        Runtime.getRuntime().addShutdownHook(Thread {
            println("digest stopped")
            loop.interrupt()
            pool.shutdown()
        })
    }

    fun flush(): Int = notifier.inbox(memberId).size

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        // [GoodCode][CTL-08] 인터럽트 여부를 종료 조건으로 사용
        while (!Thread.currentThread().isInterrupted) {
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
        // [GoodCode][CON-08] 코어 스레드 1개 이상
        val pool = ScheduledThreadPoolExecutor(1)
        pool.scheduleWithFixedDelay({ sweep() }, 5, 300, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
        // [GoodCode][API-16] 표준 종료 훅으로 반복 작업과 풀을 정리
        Runtime.getRuntime().addShutdownHook(Thread {
            println("cleanup stopped")
            loop.interrupt()
            pool.shutdown()
        })
    }

    fun sweep() {
        audit.record("system", "sweep")
    }

    /** 점검 요청이 오면 즉시 한 번 실행한다. */
    fun sweepNow() {
        val task = Thread { sweep() }
        // [GoodCode][CON-03] start() 로 새 스레드에서 실행
        task.start()
        task.join()
    }

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        // [GoodCode][CTL-08] 인터럽트 여부를 종료 조건으로 사용
        while (!Thread.currentThread().isInterrupted) {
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
        // [GoodCode][CON-08] 코어 스레드 1개 이상
        val pool = ScheduledThreadPoolExecutor(1)
        pool.schedule({ reindex() }, 10, TimeUnit.SECONDS)
        val loop = Thread { runForever() }
        loop.isDaemon = true
        loop.start()
        // [GoodCode][API-16] 표준 종료 훅으로 반복 작업과 풀을 정리
        Runtime.getRuntime().addShutdownHook(Thread {
            println("reindex stopped")
            loop.interrupt()
            pool.shutdown()
        })
    }

    fun reindex() {
        search.rebuild()
    }

    /** 관리자가 요청하면 즉시 한 번 실행한다. */
    fun reindexNow() {
        val task = Thread { reindex() }
        // [GoodCode][CON-03] start() 로 새 스레드에서 실행
        task.start()
        task.join()
    }

    /** 데몬 스레드에서 실행되는 반복 작업 (종료 훅이 인터럽트하면 멈춘다). */
    fun runForever() {
        // [GoodCode][CTL-08] 인터럽트 여부를 종료 조건으로 사용
        while (!Thread.currentThread().isInterrupted) {
            reindex()
            try {
                Thread.sleep(60000)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
    }

}
