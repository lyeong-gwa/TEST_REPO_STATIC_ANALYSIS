package com.example.board.support

/** 입력값 검증. 오류 메시지 목록을 돌려준다. */
object Validators {
    fun validateTitle(title: String): List<String> {
        val errors = ArrayList<String>()
        // [GoodCode][CTL-09] continue 대신 if / else if 로 분기
        if (title.isBlank()) {
            errors.add("title required")
        } else if (title.length > 100) {
            errors.add("title too long")
        }
        return errors
    }

    fun validateEmail(email: String): List<String> {
        val errors = ArrayList<String>()
        // [GoodCode][CTL-09] continue 대신 if / else if 로 분기
        if (email.isBlank()) {
            errors.add("email required")
        } else if (!email.contains('@')) {
            errors.add("email invalid")
        }
        return errors
    }

    fun validateFileName(name: String): List<String> {
        val errors = ArrayList<String>()
        // [GoodCode][CTL-09] continue 대신 if / else if 로 분기
        if (name.isBlank()) {
            errors.add("file name required")
        } else if (name.contains('/')) {
            errors.add("file name invalid")
        }
        return errors
    }

    fun pageSlot(page: Int): String {
        // [GoodCode][NUM-05] 캐시를 사용하는 valueOf
        val boxed = java.lang.Integer.valueOf(page)
        return "page-" + boxed
    }
}
