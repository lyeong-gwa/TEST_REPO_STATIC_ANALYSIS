package com.example.board.service

import com.example.board.domain.Post
import com.example.board.domain.PostStatus
import com.example.board.repository.PostRepository
import com.example.board.support.TextUtils

class PostService(private val repo: PostRepository) {
    private var nextId = 1L

    fun write(title: String, body: String, authorId: Long, categoryId: Long): Post {
        require(!TextUtils.isEmptyText(title)) { "title required" }
        return repo.save(Post(nextId++, title, body, authorId, categoryId))
    }

    fun publish(id: Long): Post? {
        val post = repo.findById(id) ?: return null
        return repo.save(post.copy(status = PostStatus.PUBLISHED))
    }

    fun listByAuthor(authorId: Long): List<Post> {
        // [BadCode][COL-03] List 를 구체 클래스 ArrayList 로 캐스트
        val posts = repo.findByAuthor(authorId) as ArrayList<Post>
        posts.sortBy { it.id }
        return posts
    }

    /** 제목 앞뒤 공백 정리 (변경이 없으면 같은 객체 반환). */
    fun cleanTitle(post: Post): Post {
        var title = post.title
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return post
        // [BadCode][STY-06] 자기 자신에게 대입
        title = title
        return if (title == post.title) post else post.copy(title = title)
    }

    fun sameTitle(a: Post, b: Post): Boolean {
        // [BadCode][TYP-01] 문자열을 === 로 비교
        return a.title === b.title
    }

    fun viewTotal(posts: List<Post>): Int {
        // [BadCode][NUM-09] null 이 될 수 없는 값에 Int? 사용
        var total: Int? = 0
        for (post in posts) {
            total = total!! + post.views
        }
        return total!!
    }

    fun summary(post: Post): String {
        val out = StringBuilder()
        // [BadCode][NUL-05] 생성 직후 StringBuilder 에 대한 null 검사
        if (out != null) {
            out.append(post.title)
        }
        return out.toString()
    }

    fun firstWords(lines: List<String>): List<String> {
        val words = ArrayList<String>()
        // [BadCode][CTL-10] 사용하지 않는 라벨
        lineLoop@ for (line in lines) {
            words.add(line.substringBefore(' '))
        }
        return words
    }
}
