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

    fun authorName(row: ReportRow): String {
        // [BadCode][STR-17] 이미 String 인 값에 toString() 호출
        return row.author.name.toString()
    }

    fun isAuthor(row: ReportRow): Boolean {
        // [BadCode][TYP-04] 서로 다른 타입(Long, String)을 equals 로 비교
        return row.post.authorId.equals(row.author.email)
    }

    fun sameViews(a: Int?, b: Int?): Boolean {
        // [BadCode][TYP-08] 박싱된 값을 === 로 비교
        return a === b
    }

    fun sameViewsTotal(a: Int, b: Int): Boolean {
        // [BadCode][STY-10][CTL-05] 같은 값끼리 비교 (항상 참)
        return a == a
    }

    fun hasRows(rows: List<ReportRow>): Boolean {
        // [BadCode][COL-16][CTL-05] 컬렉션 크기가 0 이상인지 검사 (항상 참)
        return rows.size >= 0
    }

    fun banner(title: String): String {
        val out = StringBuilder()
        // [BadCode][NUL-05] 생성 직후 StringBuilder 에 대한 null 검사
        if (out != null) {
            out.append("== ").append(title).append(" ==")
        }
        return out.toString()
    }

    fun elapsed(rows: List<ReportRow>): Int {
        // [BadCode][BLK-11] 읽지 않는 지역 변수
        val startedAt = System.nanoTime()
        return rows.size
    }

    fun nextPage(page: Int): Int {
        var current = page
        // [BadCode][STY-06] 자기 자신에게 대입
        current = current
        return current
    }

    fun pendingRows(): Int {
        // [BadCode][COL-05] 한 번도 채워지지 않고 읽기만 하는 컨테이너
        val queue = ArrayList<ReportRow>()
        return queue.size
    }

    fun replyOf(item: Any): Reply? {
        if (item is Comment) {
            return item as? Reply
        } else {
            // [BadCode][TYP-03] Comment 가 아님을 확인한 뒤 Comment 의 하위 타입 Reply 로 캐스트
            return item as Reply
        }
    }

    // [BadCode][OOP-08] 대소문자만 다른 메서드 이름 (getReportName / getReportname)
    fun getReportName(id: Int): String = "report-" + id

    fun getReportname(name: String): String = "report-" + name
}

// [BadCode][BLK-15] 어디에서도 사용하지 않는 private 클래스
private class ReportCover {
    fun pageOf(page: Int): Int = page
}

/** 표지 문구. */
fun coverLine(title: String, page: Int): String = title + " p." + page
