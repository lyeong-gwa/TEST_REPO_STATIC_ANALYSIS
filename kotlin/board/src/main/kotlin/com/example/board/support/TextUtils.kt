package com.example.board.support

object TextUtils {
    fun isEmptyText(text: String): Boolean {
        // [BadCode][STR-06] 빈 문자열 검사에 equals("") 사용
        return text.equals("")
    }

    fun displayName(name: String): String {
        // [BadCode][STR-17] 이미 String 인 값에 toString() 호출
        return name.toString().trim()
    }

    fun scoreWithBonus(base: Int, extra: Int, ratio: Int): Int {
        // [BadCode][STY-04] 공백이 연산자 우선순위와 다르게 보이는 식
        return base+extra * ratio
    }

    fun excerpt(text: String, max: Int): String =
        if (text.length <= max) text else text.substring(0, max) + "..."
}
