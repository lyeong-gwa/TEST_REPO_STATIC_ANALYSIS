package com.example.board.support

object TextUtils {
    fun isEmptyText(text: String): Boolean {
        // [GoodCode][STR-06] 길이로 검사하는 isEmpty() 사용
        return text.isEmpty()
    }

    fun displayName(name: String): String {
        // [GoodCode][STR-17] 불필요한 toString() 제거
        return name.trim()
    }

    fun scoreWithBonus(base: Int, extra: Int, ratio: Int): Int {
        // [GoodCode][STY-04] 공백을 우선순위에 맞게 정리
        return base + extra * ratio
    }

    fun excerpt(text: String, max: Int): String =
        if (text.length <= max) text else text.substring(0, max) + "..."
}
