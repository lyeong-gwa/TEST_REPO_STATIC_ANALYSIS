package com.example.board

import com.example.board.domain.Comment
import com.example.board.domain.Notification
import com.example.board.domain.Post
import com.example.board.repository.CategoryTagLookup
import com.example.board.repository.CommentPointers
import com.example.board.repository.MemberNameLookup
import com.example.board.repository.PostReadLog
import com.example.board.repository.PostTitleLookup
import com.example.board.repository.ReaderHistory
import com.example.board.service.AuditService
import com.example.board.service.CleanupWorker
import com.example.board.support.ChecksumOutputStream
import com.example.board.support.CommentKey
import com.example.board.support.CommentWindow
import com.example.board.support.CountingOutputStream
import com.example.board.support.DateFormats
import com.example.board.support.Digests
import com.example.board.support.DownloadStats
import com.example.board.support.LimitedOutputStream
import com.example.board.support.MemberKey
import com.example.board.support.NotificationWindow
import com.example.board.support.PostFlags
import com.example.board.support.PostKey
import com.example.board.support.PostWindow
import com.example.board.support.Quota
import com.example.board.support.ReportBuffer
import com.example.board.support.SeenLog
import com.example.board.support.Snapshots
import com.example.board.support.TempExport
import com.example.board.support.TextUtils
import com.example.board.support.UploadSession
import com.example.board.support.Validators
import com.example.board.support.ViewCounter
import com.example.board.web.Views
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Date
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupportTest {

    @Test
    fun textUtils() {
        assertTrue(TextUtils.isEmptyText(""))
        assertEquals("kim", TextUtils.displayName(" kim "))
        assertEquals(7, TextUtils.scoreWithBonus(1, 2, 3))
        assertEquals(7, Quota.windowEnd(1, 2, 3))
        assertEquals("abc...", TextUtils.excerpt("abcdef", 3))
    }

    @Test
    fun dateFormats() {
        val date = Date(1750000000000L)
        assertEquals("2025-06-15", DateFormats.postDate(date))
        assertTrue(DateFormats.fileStamp(date).startsWith("20250615_"))
        assertEquals("2025-06", DateFormats.reportMonth(date))
    }

    @Test
    fun quotaAndFlags() {
        assertEquals(6L, Quota.totalBytes(2, 3))
        assertEquals(20L, Quota.pageOffset(2, 10))
        assertEquals(12L, Quota.blockBytes(3, 4))
        assertEquals(0, Quota.reservedBytes(5))
        assertEquals(0, Quota.spillBlocks(5))
        assertEquals(0, Quota.slotMask(3))
        assertTrue(PostFlags.has(PostFlags.NOTICE or PostFlags.PINNED, PostFlags.PINNED))
        assertEquals("", PostFlags.describe(0L))
    }

    @Test
    fun validators() {
        assertEquals(listOf("title required"), Validators.validateTitle(" "))
        assertEquals(emptyList(), Validators.validateTitle("ok"))
        assertEquals(listOf("email invalid"), Validators.validateEmail("nope"))
        assertEquals(listOf("file name invalid"), Validators.validateFileName("a/b"))
        assertEquals("page-2", Validators.pageSlot(2))
    }

    @Test
    fun counters() {
        val views = ViewCounter()
        views.hit()
        views.hit()
        assertEquals(2, views.current())
        val seen = SeenLog()
        seen.seen("kim")
        assertEquals("kim", seen.last())
        val stats = DownloadStats()
        stats.add(10)
        assertEquals(10L, stats.total())
    }

    @Test
    fun keysAndTracking() {
        val member = MemberKey(1)
        val history = ReaderHistory()
        history.touch(member, 100L)
        assertEquals(100L, history.total())
        val post = PostKey(2)
        val log = PostReadLog()
        log.read(post)
        assertEquals(1, log.distinct())
        val comment = CommentKey(2, 1)
        val pointers = CommentPointers()
        pointers.markSeen(comment)
        assertEquals(1, pointers.seenCount())
        assertEquals(MemberKey(1), member)
    }

    @Test
    fun lookups() {
        val members = MemberNameLookup(mapOf("kim" to "Kim"))
        val posts = PostTitleLookup(mapOf("hello" to 1L))
        val tags = CategoryTagLookup(mapOf("NEWS" to 3))
        assertEquals("Kim", members.findByName(" kim "))
        assertEquals(1L, posts.findByTitle("Hello"))
        assertEquals(3, tags.findByTag("news"))
        assertNull(posts.find(42))
    }

    @Test
    fun streams() {
        val sink = ByteArrayOutputStream()
        val counting = CountingOutputStream(sink)
        counting.write(byteArrayOf(1, 2, 3))
        assertEquals(3L, counting.count)
        val limited = LimitedOutputStream(ByteArrayOutputStream(), 2)
        assertFailsWith<IOException> { limited.write(byteArrayOf(1, 2, 3)) }
        val checksum = ChecksumOutputStream(ByteArrayOutputStream())
        checksum.write(byteArrayOf(1, 2))
        assertEquals(33, checksum.sum)
        val sum = intArrayOf(1)
        assertTrue(Digests.sameDigest(sum, sum))
    }

    @Test
    fun windowsIterateOnce() {
        val post = Post(1, "a", "b", 1, 1)
        assertEquals(listOf(post), PostWindow(listOf(post)).toList())
        val comment = Comment(1, 1, 1, "x")
        assertEquals(listOf(comment), CommentWindow(listOf(comment)).toList())
        val note = Notification(1, 1, "n")
        assertEquals(listOf(note), NotificationWindow(listOf(note)).toList())
    }

    @Test
    fun handlesAreReleased() {
        val export = TempExport("a")
        export.close()
        assertTrue(export.released)
        assertEquals("export-a", export.label())
        val upload = UploadSession(3)
        upload.close()
        assertTrue(upload.released)
        assertEquals("upload-3", upload.label())
        val buffer = ReportBuffer(8)
        buffer.close()
        assertTrue(buffer.released)
        assertEquals(8, buffer.capacity())
    }

    @Test
    fun viewsAndSnapshots() {
        val post = Post(1, "a", "b", 1, 1)
        assertEquals(1L, Views.of(post).id)
        assertEquals(1L, Views.of(Comment(1, 1, 1, "x")).id)
        assertEquals(1L, Views.of(com.example.board.domain.Member(1, "kim", "kim@example.com")).id)
        assertEquals(-1L, Snapshots.postId(null))
        assertEquals(-1L, Snapshots.memberId(null))
        assertEquals("none", Snapshots.stateName(null))
    }

    @Test
    fun cleanupWorkerRecordsSweep() {
        val audit = AuditService()
        CleanupWorker(audit).sweep()
        assertEquals(listOf("system:sweep"), audit.entries())
    }

    // [GoodCode][TST-01] @Nested 로 표시한 inner 테스트 클래스
    @org.junit.jupiter.api.Nested
    inner class Encoding {
        @Test
        fun excerptKeepsShortText() {
            assertEquals("abc", TextUtils.excerpt("abc", 10))
        }
    }
}
