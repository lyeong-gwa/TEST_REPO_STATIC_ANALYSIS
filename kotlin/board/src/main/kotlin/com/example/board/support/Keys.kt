package com.example.board.support

// [BadCode][OOP-03] equals 만 재정의하고 hashCode 는 재정의하지 않음
class MemberKey(val id: Long) {
    override fun equals(other: Any?): Boolean = other is MemberKey && other.id == id
}

// [BadCode][OOP-03] equals 만 재정의하고 hashCode 는 재정의하지 않음
class PostKey(val id: Long) {
    override fun equals(other: Any?): Boolean = other is PostKey && other.id == id
}

// [BadCode][OOP-03] equals 만 재정의하고 hashCode 는 재정의하지 않음
class CommentKey(val postId: Long, val seq: Int) {
    override fun equals(other: Any?): Boolean = other is CommentKey && other.postId == postId && other.seq == seq
}
