package com.example.board.support

/** 게시글 스냅샷 (백업 화면용). */
interface PostSnapshot {
    // [GoodCode][OOP-11] 충돌하지 않는 이름으로 변경
    fun copyId(): Long

    fun id(): Long
}

/** 회원 스냅샷 (백업 화면용). */
interface MemberSnapshot {
    // [GoodCode][OOP-11] 충돌하지 않는 이름으로 변경
    fun copyLevel(): Int

    fun id(): Long
}

/** 임시 점검 상태. */
interface MaintenanceState {
    // [GoodCode][OOP-11] 충돌하지 않는 이름으로 변경
    fun finished(): Boolean

    fun name(): String
}

object Snapshots {
    fun postId(snapshot: PostSnapshot?): Long = snapshot?.id() ?: -1L

    fun memberId(snapshot: MemberSnapshot?): Long = snapshot?.id() ?: -1L

    fun stateName(state: MaintenanceState?): String = state?.name() ?: "none"
}
