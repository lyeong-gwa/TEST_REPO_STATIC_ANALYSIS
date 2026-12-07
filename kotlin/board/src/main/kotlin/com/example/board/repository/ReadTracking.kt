package com.example.board.repository

import com.example.board.support.CommentKey
import com.example.board.support.MemberKey
import com.example.board.support.PostKey

/** 회원별 마지막 열람 시각. */
class ReaderHistory {
    // [GoodCode][OOP-19] MemberKey 가 hashCode 를 재정의하므로 해시 맵 키로 사용 가능
    private val lastRead = HashMap<MemberKey, Long>()

    fun touch(key: MemberKey, at: Long) {
        lastRead[key] = at
    }

    fun total(): Long = lastRead.values.sum()
}

/** 게시글별 열람 기록. */
class PostReadLog {
    // [GoodCode][OOP-19] PostKey 가 hashCode 를 재정의하므로 해시 맵 키로 사용 가능
    private val counts = HashMap<PostKey, Int>()

    fun read(key: PostKey) {
        counts[key] = 1
    }

    fun distinct(): Int = counts.size
}

/** 댓글 읽음 위치. */
class CommentPointers {
    // [GoodCode][OOP-19] CommentKey 가 hashCode 를 재정의하므로 해시 맵 키로 사용 가능
    private val seen = HashMap<CommentKey, Boolean>()

    fun markSeen(key: CommentKey) {
        seen[key] = true
    }

    fun seenCount(): Int = seen.size
}
