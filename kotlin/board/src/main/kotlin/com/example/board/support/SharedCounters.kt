package com.example.board.support

/** 조회수 집계 - 여러 요청 스레드가 동시에 호출한다. */
@ThreadSafe
class ViewCounter {
    // [GoodCode][CON-10] 필드를 private 으로 두고 동기화된 메서드로만 접근
    @Volatile private var total: Int = 0

    @Synchronized
    fun hit() {
        total++
    }

    @Synchronized
    fun current(): Int = total
}

/** 마지막 접속자 기록 - 여러 요청 스레드가 동시에 호출한다. */
@ThreadSafe
class SeenLog {
    // [GoodCode][CON-10] 필드를 private 으로 두고 동기화된 메서드로만 접근
    @Volatile private var lastUser: String? = null

    @Synchronized
    fun seen(user: String) {
        lastUser = user
    }

    @Synchronized
    fun last(): String? = lastUser
}

/** 다운로드 바이트 집계 - 여러 요청 스레드가 동시에 호출한다. */
@ThreadSafe
class DownloadStats {
    // [GoodCode][CON-10] 필드를 private 으로 두고 동기화된 메서드로만 접근
    @Volatile private var bytes: Long = 0L

    @Synchronized
    fun add(size: Long) {
        bytes += size
    }

    @Synchronized
    fun total(): Long = bytes
}
