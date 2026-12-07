package com.example.board.service

import com.example.board.domain.Post
import com.example.board.repository.PostRepository

class SearchService(private val posts: PostRepository) {

    fun search(keyword: String): List<Post> {
        // [GoodCode][STR-06] 길이로 검사하는 isEmpty() 사용
        if (keyword.isEmpty()) {
            return emptyList()
        }
        return posts.findAll().filter { it.title.contains(keyword) }
    }

    fun searchBy(kind: String, keyword: String): List<Post> {
        // [GoodCode][TYP-01] 문자열 내용을 == 로 비교
        if (kind == "author") {
            return posts.findAll().filter { it.authorId.toString() == keyword }
        }
        return search(keyword)
    }

    fun titles(keyword: String): List<String> {
        val found = search(keyword)
        // [GoodCode][COL-03] 캐스트 대신 복사본 생성
        val titles = ArrayList(found.map { it.title })
        titles.sort()
        return titles
    }

    /** 검색 결과 페이지 크기 파라미터. */
    fun parseLimit(raw: String): Int {
        // [GoodCode][EXC-04] NumberFormatException 을 잡아 기본값으로 대체
        return try {
            Integer.parseInt(raw)
        } catch (e: NumberFormatException) {
            20
        }
    }

    fun scoreLine(scores: IntArray): String {
        // [GoodCode][STR-14] 배열 내용을 문자열로 변환
        return "scores=" + scores.contentToString()
    }

    fun sameViews(a: Int?, b: Int?): Boolean {
        // [BadCode][TYP-08] 박싱된 값을 === 로 비교
        return a === b
    }

    fun label(keyword: String): String {
        // [BadCode][STR-17] 이미 String 인 값에 toString() 호출
        return "search:" + keyword.toString()
    }

    fun isLongKeyword(keyword: String): Boolean {
        // [BadCode][TYP-02] String 변수에 CharSequence 타입 검사 (항상 참)
        return keyword is CharSequence && keyword.length > 30
    }

    fun describe(keyword: String): String {
        val out = StringBuilder()
        // [BadCode][NUL-05] 생성 직후 StringBuilder 에 대한 null 검사
        if (out != null) {
            out.append("keyword=").append(keyword)
        }
        return out.toString()
    }

    fun lineCount(lines: List<String>): Int {
        var count = 0
        // [BadCode][CTL-10] 사용하지 않는 라벨
        rows@ for (line in lines) {
            if (line.isNotEmpty()) count++
        }
        return count
    }

    fun rebuild() {
        // [BadCode][TST-03] @VisibleForTesting 메서드를 운영 코드에서 호출
        posts.reset()
    }

    fun elapsedLabel(keyword: String): String {
        // [BadCode][BLK-11] 읽지 않는 지역 변수
        val startedAt = System.nanoTime()
        return label(keyword)
    }
}

// [BadCode][BLK-15] 어디에서도 사용하지 않는 private 클래스
private class SearchStamp {
    fun same(at: Long): Long = at
}

/** 검색 기록 한 건을 문자열로 만든다. */
fun stampLine(keyword: String, at: Long): String = keyword + "@" + at
