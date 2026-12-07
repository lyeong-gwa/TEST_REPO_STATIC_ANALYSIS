package com.example.board.service

import com.example.board.domain.Comment
import com.example.board.domain.Member
import com.example.board.domain.Post
import com.example.board.domain.Reply
import java.util.Formatter

/** 보고서 한 행. */
class ReportRow(val post: Post, val author: Member)

class ReportService {
    private val log = java.util.logging.Logger.getLogger("report")

    fun row(post: Post, author: Member): ReportRow = ReportRow(post, author)

    fun rowText(row: ReportRow): String {
        // [GoodCode][OOP-24] 필요한 필드를 직접 사용
        return "row: " + row.post.title + " by " + row.author.name
    }

    /** 운영 보고: 월간 요약을 콘솔에 출력한다. */
    fun printMonthly(rows: List<ReportRow>) {
        // [GoodCode][API-01] 로거 사용
        log.info("monthly rows: " + rows.size)
    }

    /** 제목 줄(제목, 작성자, 조회수). */
    fun headline(row: ReportRow): String {
        // [GoodCode][STR-09] 자리표시자 수에 맞게 인자 전달
        return Formatter().format("%s / %s / %d", row.post.title, row.author.name, row.post.views).toString()
    }

    /** 작성자 줄. */
    fun byline(row: ReportRow): String {
        // [GoodCode][STR-10] 자리표시자와 인자 수를 맞춤
        return Formatter().format("by %s <%s>", row.author.name, row.author.email).toString()
    }

    fun idsLine(ids: IntArray): String {
        // [GoodCode][STR-14] 배열 내용을 문자열로 변환
        return "ids=" + ids.contentToString()
    }

    /** 제목 색인 키. */
    fun titleKey(title: String): String {
        // [GoodCode][STR-01] 새 객체를 만들지 않고 원본 문자열 사용
        val copy = title
        return "title:" + copy
    }

    fun authorName(row: ReportRow): String {
        // [GoodCode][STR-17] 불필요한 toString() 제거
        return row.author.name
    }

    fun isAuthor(row: ReportRow): Boolean {
        // [GoodCode][TYP-04] 같은 타입(회원 id)끼리 비교
        return row.post.authorId == row.author.id
    }

    fun sameViews(a: Int?, b: Int?): Boolean {
        // [GoodCode][TYP-08] 박싱된 값을 == 로 비교
        return a == b
    }

    fun sameViewsTotal(a: Int, b: Int): Boolean {
        // [GoodCode][STY-10][CTL-05] 두 게시글의 조회수를 비교
        return a == b
    }

    fun hasRows(rows: List<ReportRow>): Boolean {
        // [GoodCode][COL-16][CTL-05] 비어 있지 않은지 검사
        return rows.isNotEmpty()
    }

    fun banner(title: String): String {
        val out = StringBuilder()
        // [GoodCode][NUL-05] 불필요한 null 검사 제거
        out.append("== ").append(title).append(" ==")
        return out.toString()
    }

    fun elapsed(rows: List<ReportRow>): Int {
        // [GoodCode][BLK-11] 읽지 않는 지역 변수 제거
        return rows.size
    }

    fun nextPage(page: Int): Int {
        var current = page
        // [GoodCode][STY-06] 계산한 값을 대입
        current = current + 1
        return current
    }

    fun pendingRows(): Int {
        // [GoodCode][COL-05] 실제 값으로 채워서 사용
        val queue = ArrayList<ReportRow>(listOf(row(Post(0, "-", "-", 0, 0), Member(0, "-", "-"))))
        return queue.size
    }

    fun replyOf(item: Any): Reply? {
        if (item is Comment) {
            return item as? Reply
        } else {
            // [GoodCode][TYP-03] 도달할 수 없는 캐스트 대신 null 반환
            return null
        }
    }

    fun getReportName(id: Int): String = "report-" + id

    // [GoodCode][OOP-08] 이름을 구분되게 변경
    fun reportNameOf(name: String): String = "report-" + name
}

private class ReportCover {
    fun pageOf(page: Int): Int = page
}

/** 표지 문구. */
fun coverLine(title: String, page: Int): String {
    // [GoodCode][BLK-15] private 클래스를 실제로 사용
    return title + " p." + ReportCover().pageOf(page)
}
