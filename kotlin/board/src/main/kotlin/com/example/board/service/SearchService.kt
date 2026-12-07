package com.example.board.service

import com.example.board.domain.Post
import com.example.board.repository.PostRepository

class SearchService(private val posts: PostRepository) {

    fun search(keyword: String): List<Post> {
        // [BadCode][STR-06] 빈 문자열 검사에 equals("") 사용
        if (keyword.equals("")) {
            return emptyList()
        }
        return posts.findAll().filter { it.title.contains(keyword) }
    }

    fun searchBy(kind: String, keyword: String): List<Post> {
        // [BadCode][TYP-01] 문자열을 === 로 비교
        if (kind === "author") {
            return posts.findAll().filter { it.authorId.toString() == keyword }
        }
        return search(keyword)
    }

    fun titles(keyword: String): List<String> {
        val found = search(keyword)
        // [BadCode][COL-03] Collection 을 구체 클래스 ArrayList 로 캐스트
        val titles = (found.map { it.title } as Collection<String>) as ArrayList<String>
        titles.sort()
        return titles
    }

    /** 검색 결과 페이지 크기 파라미터. */
    fun parseLimit(raw: String): Int {
        // [BadCode][EXC-04] NumberFormatException 을 잡지 않는 parseInt
        return Integer.parseInt(raw)
    }

    fun scoreLine(scores: IntArray): String {
        // [BadCode][STR-14] 배열을 문자열에 이어 붙임 (참조 문자열 출력)
        return "scores=" + scores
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

    /** 검색어 색인 키. */
    fun indexKey(keyword: String): String {
        // [BadCode][STR-01] 문자열을 복사하는 불필요한 String 생성자
        val copy = java.lang.String(keyword)
        return "idx:" + copy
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
