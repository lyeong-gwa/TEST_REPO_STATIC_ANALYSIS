package com.example.board.service

import com.example.board.domain.Attachment
import com.example.board.repository.AttachmentRepository
import com.example.board.support.Quota

class AttachmentService(private val repo: AttachmentRepository) {
    private var nextId = 1L

    fun attach(postId: Long, fileName: String, size: Long): Attachment =
        repo.save(Attachment(nextId++, postId, fileName, size))

    fun usedBytes(postId: Long): Long = repo.findByPost(postId).sumOf { it.size }

    fun totalFor(count: Int, size: Int): Long = Quota.totalBytes(count, size)

    /** 업로드 폼의 크기 파라미터(KB). */
    fun parseSizeKb(raw: String): Long {
        // [GoodCode][EXC-04] NumberFormatException 을 잡아 0 으로 대체
        return try {
            java.lang.Long.parseLong(raw.trim()) * 1024L
        } catch (e: NumberFormatException) {
            0L
        }
    }

    fun slotLabel(slot: Int): String {
        // [GoodCode][NUM-05] 캐시를 사용하는 valueOf
        val boxed = Integer.valueOf(slot)
        return "slot-" + boxed
    }

    fun sameChecksum(a: IntArray, b: IntArray): Boolean {
        // [GoodCode][COL-14] 배열 내용을 비교하는 contentEquals
        return a.contentEquals(b)
    }

    fun checksumKey(sum: IntArray): Int {
        // [GoodCode][COL-14] 배열 내용 기반 contentHashCode
        return sum.contentHashCode()
    }

    fun storeTime(postId: Long): Long {
        // [BadCode][BLK-11] 읽지 않는 지역 변수
        val startedAt = System.nanoTime()
        return usedBytes(postId)
    }

    fun checksumLine(sum: IntArray): String {
        // [BadCode][STR-14] 배열을 문자열에 이어 붙임 (참조 문자열 출력)
        return "checksum=" + sum
    }

    fun isTextFile(name: String): Boolean {
        // [BadCode][TYP-02] String 변수에 CharSequence 타입 검사 (항상 참)
        return name is CharSequence && name.endsWith(".txt")
    }
}
