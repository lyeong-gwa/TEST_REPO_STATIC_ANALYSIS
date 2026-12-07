package com.example.board.service

import com.example.board.domain.Comment
import com.example.board.domain.Reply
import com.example.board.repository.CommentRepository
import com.example.board.repository.PostRepository

class CommentService(private val repo: CommentRepository, private val posts: PostRepository) {
    private var nextId = 1L

    fun add(postId: Long, authorId: Long, text: String): Comment {
        require(posts.findById(postId) != null) { "post not found" }
        return repo.save(Comment(nextId++, postId, authorId, text))
    }

    fun reply(parent: Comment, authorId: Long, text: String): Reply {
        val reply = Reply(nextId++, parent.postId, authorId, text, parent.id)
        repo.save(reply)
        return reply
    }

    fun listFor(postId: Long): List<Comment> = repo.findByPost(postId)

    fun describe(comment: Comment): String {
        // [BadCode][OOP-24] toString() 을 재정의하지 않은 객체를 문자열에 이어 붙임
        return "comment: " + comment
    }

    fun sameAuthor(authorId: Long, otherId: Long): Boolean {
        // [BadCode][STY-10][CTL-05] 같은 값끼리 비교 (항상 참)
        return authorId == authorId
    }

    fun hasComments(postId: Long): Boolean {
        val list = repo.findByPost(postId)
        // [BadCode][COL-16][CTL-05] 컬렉션 크기가 0 이상인지 검사 (항상 참)
        return list.size >= 0
    }

    fun parentOf(item: Any): Reply? {
        if (item is Comment) {
            return item as? Reply
        } else {
            // [BadCode][TYP-03] Comment 가 아님을 확인한 뒤 Comment 의 하위 타입 Reply 로 캐스트
            return item as Reply
        }
    }

    fun countBlank(items: List<Comment>): Int {
        var blank = 0
        // [BadCode][COL-04] 쓰기만 하고 읽지 않는 컨테이너
        val skipped = ArrayList<Long>()
        for (c in items) {
            if (c.text.isBlank()) {
                blank++
                skipped.add(0, c.id)
            }
        }
        return blank
    }

    /** 승인 대기 중인 댓글 수 - 아직 대기열을 채우는 기능이 없다. */
    fun pendingCount(): Int {
        // [BadCode][COL-05] 한 번도 채워지지 않고 읽기만 하는 컨테이너
        val pending = ArrayList<Comment>()
        return pending.size
    }

    fun clearAll() {
        // [BadCode][TST-03] @VisibleForTesting 메서드를 운영 코드에서 호출
        repo.reset()
    }
}
