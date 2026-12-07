package com.example.board

import com.example.board.app.BoardApp
import com.example.board.domain.Comment
import com.example.board.domain.MemberRole
import com.example.board.domain.Reply
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServiceFlowTest {
    private val app = BoardApp()

    @Test
    fun bootstrapCreatesPostCommentAndNotification() {
        val post = app.bootstrap()
        assertEquals("first post", post.title)
        assertEquals(1, app.commentService.listFor(post.id).size)
        assertEquals("notice", app.categories.findById(post.categoryId)!!.name)
        assertEquals(1, app.notificationService.inbox(post.authorId).size)
        assertEquals(listOf("kim:bootstrap"), app.auditService.entries())
    }

    @Test
    fun memberRegistrationAndLookup() {
        val member = app.memberService.register("lee", "lee@example.com")
        assertEquals(member, app.memberService.find(member.id))
        assertEquals(1, app.memberService.parsePage(" 1 "))
        assertEquals("lee", app.memberService.getUserName(member.id))
        assertTrue(!app.memberService.isLongName("lee"))
        assertEquals("member:lee", app.memberService.displayKey("lee"))
        val owned = app.postService.write("mine", "body", member.id, 1)
        assertEquals("lee", app.memberService.ownerLabel(owned))
        assertEquals("unknown", app.memberService.ownerLabel(app.postService.write("x", "body", 999, 1)))
        assertEquals("lee", app.memberService.nameByEmail("lee@example.com"))
    }

    @Test
    fun postWritingAndListing() {
        val post = app.postService.write("title", "body", 7, 1)
        app.postService.write("other", "body", 7, 1)
        assertEquals(2, app.postService.listByAuthor(7).size)
        assertEquals(post, app.postService.cleanTitle(post))
        assertTrue(app.postService.sameTitle(post, post.copy(id = 99)))
        assertEquals(0, app.postService.viewTotal(app.postService.listByAuthor(7)))
        assertEquals("title", app.postService.summary(post))
        assertEquals(listOf("hello", "bye"), app.postService.firstWords(listOf("hello world", "bye now")))
        assertNotNull(app.postService.publish(post.id))
        assertNull(app.postService.publish(12345))
    }

    @Test
    fun commentsAndReplies() {
        val post = app.postService.write("title", "body", 7, 1)
        val comment = app.commentService.add(post.id, 7, "nice")
        val reply = app.commentService.reply(comment, 7, "thanks")
        assertEquals(comment.id, reply.parentId)
        assertTrue(app.commentService.describe(comment).startsWith("comment: "))
        assertTrue(app.commentService.sameAuthor(comment.authorId, reply.authorId))
        assertTrue(app.commentService.hasComments(post.id))
        assertEquals(reply, app.commentService.parentOf(reply))
        assertNull(app.commentService.parentOf(comment))
        assertEquals(1, app.commentService.countBlank(listOf(Comment(1, 1, 1, " "), Comment(2, 1, 1, "x"))))
        app.commentService.clearAll()
        assertEquals(0, app.comments.count())
    }

    @Test
    fun attachments() {
        val a = app.attachmentService.attach(1, "a.txt", 100)
        app.attachmentService.attach(1, "b.txt", 50)
        assertEquals(150L, app.attachmentService.usedBytes(a.postId))
        assertEquals(6L, app.attachmentService.totalFor(2, 3))
        assertEquals(2048L, app.attachmentService.parseSizeKb("2"))
        assertEquals("slot-3", app.attachmentService.slotLabel(3))
        val sum = intArrayOf(1, 2)
        assertTrue(app.attachmentService.sameChecksum(sum, sum))
        assertEquals(150L, app.attachmentService.storeTime(1))
        assertTrue(app.attachmentService.isTextFile("a.txt"))
    }

    @Test
    fun searching() {
        app.postService.write("kotlin board", "body", 3, 1)
        app.postService.write("java board", "body", 4, 1)
        assertEquals(2, app.searchService.search("board").size)
        assertEquals(0, app.searchService.search("").size)
        assertEquals(1, app.searchService.searchBy("author", "3").size)
        assertEquals(listOf("java board", "kotlin board"), app.searchService.titles("board"))
        assertEquals(5, app.searchService.parseLimit("5"))
        assertTrue(app.searchService.scoreLine(intArrayOf(1)).startsWith("scores="))
        assertTrue(app.attachmentService.checksumLine(intArrayOf(1)).startsWith("checksum="))
        assertTrue(app.reportService.idsLine(intArrayOf(1)).startsWith("ids="))
        assertTrue(app.searchService.sameViews(1, 1))
        assertEquals("search:x", app.searchService.label("x"))
        assertEquals("keyword=x", app.searchService.describe("x"))
        assertEquals(1, app.searchService.lineCount(listOf("a", "")))
        assertEquals("search:x", app.searchService.elapsedLabel("x"))
        assertEquals("x@5", com.example.board.service.stampLine("x", 5))
        assertEquals("idx:x", app.searchService.indexKey("x"))
        assertTrue(!app.searchService.isLongKeyword("x"))
        assertTrue(app.searchService.isLongKeyword("x".repeat(31)))
        app.searchService.rebuild()
        assertEquals(0, app.posts.count())
    }

    @Test
    fun notifications() {
        val member = app.memberService.register("park", "park@example.com")
        app.notificationService.notify(member, "hi")
        app.notificationService.deliverNow(member, "now")
        assertEquals(2, app.notificationService.inbox(member.id).size)
        val mention = com.example.board.service.Mention(member, "hello")
        assertTrue(app.notificationService.mentionLine(mention).startsWith("mention: "))
        assertEquals("email", app.notificationService.channelOf("mail"))
        assertEquals("web", app.notificationService.channelOf("sms"))
        assertEquals(6, app.notificationService.unreadTotal(listOf(1, 2, 3)))
        assertEquals("a", app.notificationService.target("a"))
    }

    @Test
    fun auditAndStatistics() {
        app.auditService.record("a", "login")
        assertTrue(app.auditService.summary("a", 2).startsWith("a"))
        app.auditService.rotate()
        assertEquals(0, app.auditService.entries().size)
        val buckets = app.statisticsService.weekdayBuckets(listOf(0, 7, 3))
        assertEquals(2, buckets[0])
        val post = app.postService.write("t", "b", 1, 1)
        assertEquals(0, app.statisticsService.averageViews(listOf(post)))
        assertEquals("normal", app.statisticsService.bucketOf(10))
        assertEquals("popular", app.statisticsService.bucketOf(150))
        assertTrue(app.statisticsService.sameCategory(post.categoryId, post.categoryId))
        assertEquals(6L, app.statisticsService.slotsFor(2, 3))
        assertEquals(2, app.statisticsService.boxedAverage(listOf(1, 2, 3)))
        assertEquals("stat-4", app.statisticsService.labelOf(4))
        assertEquals(3, app.statisticsService.copyCounts(arrayListOf(1, 2)))
        assertEquals(2, app.statisticsService.writeOnlyTotal(listOf(1, 2)))
        assertEquals("rank-1", app.statisticsService.getRank(1))
        assertEquals(2, app.statisticsService.countPositive(listOf(1, -1, 2)))
        assertEquals(-5, app.statisticsService.weighted(1, 2, 3))
        assertTrue(app.statisticsService.rankNote(1, "x").startsWith("1. x"))
        assertTrue(app.statisticsService.sameCount(5L, 5L))
        assertEquals("a=1", com.example.board.service.bucketLine("a", 1))
        assertEquals("rank-x", app.statisticsService.rankByName("x"))
    }

    @Test
    fun reports() {
        val member = app.memberService.register("choi", "choi@example.com")
        val post = app.postService.write("report me", "body", member.id, 1)
        val row = app.reportService.row(post, member)
        assertTrue(app.reportService.rowText(row).startsWith("row: "))
        assertTrue(app.reportService.byline(row).startsWith("by choi"))
        assertEquals("choi", app.reportService.authorName(row))
        assertTrue(app.reportService.sameViews(2, 2))
        assertTrue(app.reportService.sameViewsTotal(post.views, post.views))
        assertTrue(app.reportService.hasRows(listOf(row)))
        assertEquals("== t ==", app.reportService.banner("t"))
        assertEquals(1, app.reportService.elapsed(listOf(row)))
        assertEquals(Reply::class, app.reportService.replyOf(Reply(1, 1, 1, "x", 2))!!::class)
        assertEquals("report-1", app.reportService.getReportName(1))
        assertEquals("title:report me", app.reportService.titleKey("report me"))
        assertEquals("cover p.2", com.example.board.service.coverLine("cover", 2))
        assertEquals("report-x", app.reportService.reportNameOf("x"))
    }

    @Test
    fun rolesDefaultToUser() {
        val member = app.memberService.register("han", "han@example.com")
        assertEquals(MemberRole.USER, member.role)
        assertEquals(MemberRole.MANAGER, app.memberService.promote(member.id)!!.role)
    }

    // [GoodCode][TST-01] @Nested 로 표시한 inner 테스트 클래스
    @org.junit.jupiter.api.Nested
    inner class Purge {
        @Test
        fun purgeEmptiesMembers() {
            app.memberService.register("x", "x@example.com")
            app.memberService.purge()
            assertEquals(0, app.members.count())
        }
    }
}
