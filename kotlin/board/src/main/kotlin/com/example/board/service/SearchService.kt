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
        // [GoodCode][TYP-08] 박싱된 값을 == 로 비교
        return a == b
    }

    fun label(keyword: String): String {
        // [GoodCode][STR-17] 불필요한 toString() 제거
        return "search:" + keyword
    }

    fun isLongKeyword(keyword: String): Boolean {
        // [GoodCode][TYP-02] 불필요한 타입 검사 제거
        return keyword.length > 30
    }

    /** 검색어 색인 키. */
    fun indexKey(keyword: String): String {
        // [GoodCode][STR-01] 새 객체를 만들지 않고 원본 문자열 사용
        val copy = keyword
        return "idx:" + copy
    }

    fun describe(keyword: String): String {
        val out = StringBuilder()
        // [GoodCode][NUL-05] 불필요한 null 검사 제거
        out.append("keyword=").append(keyword)
        return out.toString()
    }

    fun lineCount(lines: List<String>): Int {
        var count = 0
        // [GoodCode][CTL-10] 사용하지 않는 라벨 제거
        for (line in lines) {
            if (line.isNotEmpty()) count++
        }
        return count
    }

    fun rebuild() {
        // [GoodCode][TST-03] 운영용 메서드 호출
        posts.removeAll()
    }

    fun elapsedLabel(keyword: String): String {
        // [GoodCode][BLK-11] 읽지 않는 지역 변수 제거
        return label(keyword)
    }
}

private class SearchStamp {
    fun same(at: Long): Long = at
}

/** 검색 기록 한 건을 문자열로 만든다. */
fun stampLine(keyword: String, at: Long): String {
    // [GoodCode][BLK-15] private 클래스를 실제로 사용
    return keyword + "@" + SearchStamp().same(at)
}
