package com.example.board.repository

import com.example.board.domain.Attachment
import com.example.board.domain.Category
import com.example.board.domain.Comment
import com.example.board.domain.Member
import com.example.board.domain.Notification
import com.example.board.domain.Post
import com.example.board.support.VisibleForTesting

/** 메모리 저장소 공통 구현. */
open class InMemoryRepository<T>(private val idOf: (T) -> Long) {
    private val items = LinkedHashMap<Long, T>()

    fun save(item: T): T {
        items[idOf(item)] = item
        return item
    }

    fun findById(id: Long): T? = items[id]

    fun findAll(): List<T> = ArrayList(items.values)

    fun delete(id: Long): Boolean = items.remove(id) != null

    fun count(): Int = items.size

    fun removeAll() {
        items.clear()
    }
}

class MemberRepository : InMemoryRepository<Member>({ it.id }) {
    fun findByEmail(email: String): Member? = findAll().firstOrNull { it.email == email }

    @VisibleForTesting
    fun reset() {
        removeAll()
    }
}

class PostRepository : InMemoryRepository<Post>({ it.id }) {
    fun findByAuthor(authorId: Long): List<Post> = findAll().filter { it.authorId == authorId }

    fun findByCategory(categoryId: Long): List<Post> = findAll().filter { it.categoryId == categoryId }

    @VisibleForTesting
    fun reset() {
        removeAll()
    }
}

class CommentRepository : InMemoryRepository<Comment>({ it.id }) {
    fun findByPost(postId: Long): List<Comment> = findAll().filter { it.postId == postId }

    @VisibleForTesting
    fun reset() {
        removeAll()
    }
}

class AttachmentRepository : InMemoryRepository<Attachment>({ it.id }) {
    fun findByPost(postId: Long): List<Attachment> = findAll().filter { it.postId == postId }
}

class NotificationRepository : InMemoryRepository<Notification>({ it.id }) {
    fun findByMember(memberId: Long): List<Notification> = findAll().filter { it.memberId == memberId }
}

class CategoryRepository : InMemoryRepository<Category>({ it.id })
