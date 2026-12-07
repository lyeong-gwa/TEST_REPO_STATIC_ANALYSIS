package com.example.board.app

import com.example.board.domain.Category
import com.example.board.domain.Member
import com.example.board.domain.Post
import com.example.board.repository.AttachmentRepository
import com.example.board.repository.CategoryRepository
import com.example.board.repository.CommentRepository
import com.example.board.repository.MemberRepository
import com.example.board.repository.NotificationRepository
import com.example.board.repository.PostRepository
import com.example.board.service.AttachmentService
import com.example.board.service.AuditService
import com.example.board.service.CleanupWorker
import com.example.board.service.CommentService
import com.example.board.service.DigestWorker
import com.example.board.service.MemberService
import com.example.board.service.NotificationService
import com.example.board.service.PostService
import com.example.board.service.ReindexWorker
import com.example.board.service.ReportService
import com.example.board.service.SearchService
import com.example.board.service.StatisticsService

/** 서비스 조립. 테스트와 운영 진입점이 함께 사용한다. */
class BoardApp {
    val members = MemberRepository()
    val posts = PostRepository()
    val comments = CommentRepository()
    val attachments = AttachmentRepository()
    val notifications = NotificationRepository()
    val categories = CategoryRepository()

    val memberService = MemberService(members)
    val postService = PostService(posts)
    val commentService = CommentService(comments, posts)
    val attachmentService = AttachmentService(attachments)
    val searchService = SearchService(posts)
    val notificationService = NotificationService(notifications)
    val auditService = AuditService()
    val statisticsService = StatisticsService()
    val reportService = ReportService()

    /** 가입 -> 글쓰기 -> 댓글 -> 알림까지 한 번에 처리한다. */
    fun bootstrap(): Post {
        val author: Member = memberService.register("kim", "kim@example.com")
        val category = categories.save(Category(1, "notice"))
        val post = postService.write("first post", "hello board", author.id, category.id)
        commentService.add(post.id, author.id, "first comment")
        notificationService.notify(author, "welcome")
        auditService.record(author.name, "bootstrap")
        return post
    }

    /** 운영 점검 루틴 (서버 기동 시 한 번 호출, 테스트에서는 호출하지 않는다). */
    fun maintenance(post: Post) {
        val author = memberService.find(post.authorId) ?: return
        val row = reportService.row(post, author)
        reportService.printMonthly(listOf(row))
        reportService.headline(row)
        notificationService.printStatus(author.id)
        notificationService.deliverNow(author, "maintenance")
        auditService.dump()
        auditService.line(author.name, "maintenance", 0L)
        statisticsService.weekendTotal()
        statisticsService.lastQuarter()
        statisticsService.gradeTotal()
        statisticsService.rankTitle(1, "kim")
        statisticsService.readOnlyTotal()
        statisticsService.isEmptyStat(listOf(1))
        statisticsService.clampPage(1, 10)
        reportService.nextPage(1)
        reportService.pendingRows()
        reportService.isAuthor(row)
        reportService.hasRows(listOf(row))
        notificationService.isAuthorNotified(post, author)
        attachmentService.checksumKey(intArrayOf(1))
        statisticsService.writeOnlyTotal(listOf(1, 2))
        memberService.isOwner(post, author)
        memberService.purge()
        commentService.clearAll()
        commentService.pendingCount()
        searchService.rebuild()
        reportService.titleKey(post.title)
        searchService.indexKey(post.title)
        memberService.displayKey(author.name)
        memberService.ownerLabel(post)
        searchService.isLongKeyword(post.title)
        DigestWorker(notificationService).start(author.id)
        CleanupWorker(auditService).start()
        ReindexWorker(searchService).start()
        CleanupWorker(auditService).sweepNow()
        ReindexWorker(searchService).reindexNow()
    }
}

fun main() {
    val app = BoardApp()
    val post = app.bootstrap()
    app.maintenance(post)
}
