package com.example.board.support

import com.example.board.domain.Comment
import com.example.board.domain.Notification
import com.example.board.domain.Post
import java.io.IOException
import java.io.OutputStream

/** 내보내기 스트림에 쓴 바이트 수를 센다. */
class CountingOutputStream(private val target: OutputStream) : OutputStream() {
    var count = 0L
        private set

    override fun write(b: Int) {
        target.write(b)
        count++
    }

    // [GoodCode][RES-03] 배열 단위 write 도 구현
    override fun write(b: ByteArray, off: Int, len: Int) {
        target.write(b, off, len)
        count += len
    }
}

/** 내려받기 크기를 제한한다. */
class LimitedOutputStream(private val target: OutputStream, private val limit: Int) : OutputStream() {
    private var written = 0

    override fun write(b: Int) {
        if (written >= limit) throw IOException("limit exceeded")
        target.write(b)
        written++
    }

    // [GoodCode][RES-03] 배열 단위 write 도 구현
    override fun write(b: ByteArray, off: Int, len: Int) {
        if (written + len > limit) throw IOException("limit exceeded")
        target.write(b, off, len)
        written += len
    }
}

/** 쓴 내용의 체크섬을 계산한다. */
class ChecksumOutputStream(private val target: OutputStream) : OutputStream() {
    var sum = 0
        private set

    override fun write(b: Int) {
        sum = sum * 31 + b
        target.write(b)
    }

    // [GoodCode][RES-03] 배열 단위 write 도 구현
    override fun write(b: ByteArray, off: Int, len: Int) {
        for (i in off until off + len) {
            sum = sum * 31 + b[i]
        }
        target.write(b, off, len)
    }
}

/** 목록 화면에서 게시글을 한 건씩 훑는다. */
// [BadCode][COL-10] 자기 자신을 반복자로 돌려주는 Iterable (두 번째 순회가 비어 있음)
class PostWindow(private val posts: List<Post>) : Iterator<Post>, Iterable<Post> {
    private var index = 0

    override fun hasNext(): Boolean = index < posts.size

    override fun next(): Post = posts[index++]

    override fun iterator(): Iterator<Post> = this
}

/** 댓글 목록을 한 건씩 훑는다. */
// [BadCode][COL-10] 자기 자신을 반복자로 돌려주는 Iterable (두 번째 순회가 비어 있음)
class CommentWindow(private val comments: List<Comment>) : Iterator<Comment>, Iterable<Comment> {
    private var index = 0

    override fun hasNext(): Boolean = index < comments.size

    override fun next(): Comment = comments[index++]

    override fun iterator(): Iterator<Comment> = this
}

/** 알림 목록을 한 건씩 훑는다. */
// [BadCode][COL-10] 자기 자신을 반복자로 돌려주는 Iterable (두 번째 순회가 비어 있음)
class NotificationWindow(private val items: List<Notification>) : Iterator<Notification>, Iterable<Notification> {
    private var index = 0

    override fun hasNext(): Boolean = index < items.size

    override fun next(): Notification = items[index++]

    override fun iterator(): Iterator<Notification> = this
}

/** 내보내기 임시 파일 핸들. */
class TempExport(private val name: String) {
    var released = false
        private set

    private fun release() {
        released = true
    }

    protected fun finalize() {
        release()
    }

    fun close() {
        // [BadCode][API-14] finalize() 를 직접 호출
        finalize()
    }

    fun label(): String = "export-" + name
}

/** 업로드 중인 파일 핸들. */
class UploadSession(private val id: Long) {
    var released = false
        private set

    private fun release() {
        released = true
    }

    protected fun finalize() {
        release()
    }

    fun close() {
        // [BadCode][API-14] finalize() 를 직접 호출
        this.finalize()
    }

    fun label(): String = "upload-" + id
}

/** 보고서 임시 버퍼. */
class ReportBuffer(private val size: Int) {
    var released = false
        private set

    private fun release() {
        released = true
    }

    protected fun finalize() {
        release()
    }

    fun close() {
        // [BadCode][API-14] finalize() 를 직접 호출
        finalize()
    }

    fun capacity(): Int = size
}

object Digests {
    fun sameDigest(a: IntArray, b: IntArray): Boolean {
        // [BadCode][COL-14] 배열에 equals 사용 (참조 비교)
        return a.equals(b)
    }
}
