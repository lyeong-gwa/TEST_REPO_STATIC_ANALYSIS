package com.example.board.support

class MemberKey(val id: Long) {
    override fun equals(other: Any?): Boolean = other is MemberKey && other.id == id

    // [GoodCode][OOP-03] equals 와 함께 hashCode 재정의
    override fun hashCode(): Int = id.hashCode()
}

class PostKey(val id: Long) {
    override fun equals(other: Any?): Boolean = other is PostKey && other.id == id

    // [GoodCode][OOP-03] equals 와 함께 hashCode 재정의
    override fun hashCode(): Int = id.hashCode()
}

class CommentKey(val postId: Long, val seq: Int) {
    override fun equals(other: Any?): Boolean = other is CommentKey && other.postId == postId && other.seq == seq

    // [GoodCode][OOP-03] equals 와 함께 hashCode 재정의
    override fun hashCode(): Int = postId.hashCode() * 31 + seq
}
