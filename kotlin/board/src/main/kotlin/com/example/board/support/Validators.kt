package com.example.board.support

/** 입력값 검증. 오류 메시지 목록을 돌려준다. */
object Validators {
    fun validateTitle(title: String): List<String> {
        val errors = ArrayList<String>()
        do {
            if (title.isBlank()) {
                errors.add("title required")
                // [BadCode][CTL-09] 한 번만 실행되는 do-while(false) 안의 continue
                continue
            }
            if (title.length > 100) {
                errors.add("title too long")
            }
        } while (false)
        return errors
    }

    fun validateEmail(email: String): List<String> {
        val errors = ArrayList<String>()
        do {
            if (email.isBlank()) {
                errors.add("email required")
                // [BadCode][CTL-09] 한 번만 실행되는 do-while(false) 안의 continue
                continue
            }
            if (!email.contains('@')) {
                errors.add("email invalid")
            }
        } while (false)
        return errors
    }

    fun validateFileName(name: String): List<String> {
        val errors = ArrayList<String>()
        do {
            if (name.isBlank()) {
                errors.add("file name required")
                // [BadCode][CTL-09] 한 번만 실행되는 do-while(false) 안의 continue
                continue
            }
            if (name.contains('/')) {
                errors.add("file name invalid")
            }
        } while (false)
        return errors
    }

    fun pageSlot(page: Int): String {
        // [BadCode][NUM-05] 박싱 생성자 호출
        val boxed = java.lang.Integer(page)
        return "page-" + boxed
    }
}
