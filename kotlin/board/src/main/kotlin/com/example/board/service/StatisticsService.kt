package com.example.board.service

import com.example.board.domain.Post
import com.example.board.support.Quota

class StatisticsService {

    /** 요일별(월=0 ... 일=6) 게시글 수. */
    fun weekdayBuckets(days: List<Int>): IntArray {
        val buckets = IntArray(7)
        for (day in days) {
            buckets[day % 7]++
        }
        return buckets
    }

    /** 주말(토, 일) 합계 - 운영 보고서에서만 사용. */
    fun weekendTotal(): Int {
        val buckets = intArrayOf(0, 0, 0, 0, 0, 0, 0)
        // [BadCode][COL-15] 길이 7 배열의 인덱스 7 접근
        return buckets[5] + buckets[6] + buckets[7]
    }

    /** 4분기 합계 - 운영 보고서에서만 사용. */
    fun lastQuarter(): Int {
        val quarters = intArrayOf(10, 20, 30, 40)
        // [BadCode][COL-15] 길이 4 배열의 인덱스 4 접근
        return quarters[3] + quarters[4]
    }

    /** 등급별 건수 합계 - 운영 보고서에서만 사용. */
    fun gradeTotal(): Int {
        val grades = intArrayOf(1, 2, 3)
        // [BadCode][COL-15] 길이 3 배열의 인덱스 3 접근
        return grades[0] + grades[3]
    }

    fun averageViews(posts: List<Post>): Int {
        if (posts.isEmpty()) return 0
        return posts.sumOf { it.views } / posts.size
    }

    fun bucketOf(views: Int): String {
        if (views > 100) {
            // [BadCode][CTL-05] 바깥 조건과 모순되는 안쪽 조건 (항상 거짓)
            if (views < 50) {
                return "never"
            }
            return "popular"
        }
        return "normal"
    }

    fun sameCategory(a: Long, b: Long): Boolean {
        // [BadCode][STY-10][CTL-05] 같은 값끼리 비교 (항상 참)
        return a == a
    }

    fun isEmptyStat(counts: List<Int>): Boolean {
        // [BadCode][COL-16][CTL-05] 컬렉션 크기가 0 보다 작은지 검사 (항상 거짓)
        return counts.size < 0
    }

    fun slotsFor(count: Int, size: Int): Long = Quota.totalBytes(count, size)

    fun boxedAverage(counts: List<Int>): Int {
        // [BadCode][NUM-09] null 이 될 수 없는 값에 Long? 사용
        var sum: Long? = 0L
        for (count in counts) {
            sum = sum!! + count
        }
        return (sum!! / counts.size).toInt()
    }

    fun labelOf(index: Int): String {
        // [BadCode][NUM-05] 박싱 생성자 호출
        val boxed = java.lang.Long(index.toLong())
        return "stat-" + boxed
    }

    fun copyCounts(source: List<Int>): Int {
        // [BadCode][COL-03] List 를 구체 클래스 ArrayList 로 캐스트
        val copy = source as ArrayList<Int>
        copy.add(0)
        return copy.size
    }

    fun readOnlyTotal(): Int {
        // [BadCode][COL-05] 한 번도 채워지지 않고 읽기만 하는 컨테이너
        val samples = ArrayList<Int>()
        return samples.size
    }

    fun writeOnlyTotal(counts: List<Int>): Int {
        // [BadCode][COL-04] 쓰기만 하고 읽지 않는 컨테이너
        val history = ArrayList<Int>()
        history.add(0, counts.size)
        history.clear()
        return counts.size
    }

    fun clampPage(page: Int, size: Int): Int {
        var offset = page * size
        // [BadCode][STY-06] 자기 자신에게 대입
        offset = offset
        return offset
    }

    // [BadCode][OOP-08] 대소문자만 다른 메서드 이름 (getRank / getrank)
    fun getRank(grade: Int): String = "rank-" + grade

    fun getrank(name: String): String = "rank-" + name

    fun countPositive(values: List<Int>): Int {
        var count = 0
        // [BadCode][CTL-10] 사용하지 않는 라벨
        positives@ for (value in values) {
            if (value > 0) count++
        }
        return count
    }

    fun weighted(base: Int, bonus: Int, rate: Int): Int {
        // [BadCode][STY-04] 공백이 연산자 우선순위와 다르게 보이는 식
        return base-bonus * rate
    }

    /** 운영 보고서의 순위 제목 줄. */
    fun rankTitle(index: Int, name: String): String {
        // [BadCode][STR-09] 형식 문자열의 자리표시자보다 인자가 적음
        return java.lang.String.format("%d. %s (%s)", index, name)
    }

    fun rankNote(index: Int, name: String): String {
        // [BadCode][STR-10] 형식 문자열이 쓰지 않는 인자를 전달
        return java.lang.String.format("%d. %s", index, name, getRank(index))
    }

    fun sameCount(a: Long?, b: Long?): Boolean {
        // [BadCode][TYP-08] 박싱된 값을 === 로 비교
        return a === b
    }
}

// [BadCode][BLK-15] 어디에서도 사용하지 않는 private 클래스
private class BucketLabel {
    fun countOf(count: Int): Int = count
}

/** 집계 한 줄. */
fun bucketLine(name: String, count: Int): String = name + "=" + count
