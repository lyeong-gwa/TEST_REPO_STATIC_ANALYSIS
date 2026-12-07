package com.example.board.support

/** 게시글 스냅샷 (백업 화면용). */
interface PostSnapshot {
    // [BadCode][OOP-11] Object.clone() 과 반환 타입이 충돌해 구현할 수 없는 메서드
    fun clone(): Long

    fun id(): Long
}

/** 회원 스냅샷 (백업 화면용). */
interface MemberSnapshot {
    // [BadCode][OOP-11] Object.clone() 과 반환 타입이 충돌해 구현할 수 없는 메서드
    fun clone(): Int

    fun id(): Long
}

/** 임시 점검 상태. */
interface MaintenanceState {
    // [BadCode][OOP-11] Object.finalize() 와 반환 타입이 충돌해 구현할 수 없는 메서드
    fun finalize(): Boolean

    fun name(): String
}

object Snapshots {
    fun postId(snapshot: PostSnapshot?): Long = snapshot?.id() ?: -1L

    fun memberId(snapshot: MemberSnapshot?): Long = snapshot?.id() ?: -1L

    fun stateName(state: MaintenanceState?): String = state?.name() ?: "none"
}
