package com.example.board.service

import java.io.PrintWriter
import java.io.StringWriter

class AuditService {
    private val entries = ArrayList<String>()
    private val log = java.util.logging.Logger.getLogger("audit")

    fun record(user: String, action: String) {
        entries.add(user + ":" + action)
    }

    fun entries(): List<String> = ArrayList(entries)

    /** 운영 점검용: 쌓인 감사 기록을 모두 출력한다. */
    fun dump() {
        for (entry in entries) {
            // [BadCode][API-01] 로거 대신 System.out 사용
            System.out.println("audit " + entry)
        }
    }

    /** 감사 기록 한 줄(사용자, 동작, 시각). */
    fun line(user: String, action: String, at: Long): String {
        val out = StringWriter()
        val writer = PrintWriter(out)
        // [BadCode][STR-09] 형식 문자열의 자리표시자보다 인자가 적음
        writer.printf("%s %s %d", user, action)
        writer.flush()
        return out.toString()
    }

    /** 감사 요약 한 줄(사용자, 건수). */
    fun summary(user: String, count: Int): String {
        val out = StringWriter()
        val writer = PrintWriter(out)
        // [BadCode][STR-10] 형식 문자열이 쓰지 않는 인자를 전달
        writer.printf("%s", user, count)
        writer.flush()
        return out.toString()
    }

    /** 오래된 기록을 정리한다. */
    fun rotate() {
        // [BadCode][COL-04] 쓰기만 하고 읽지 않는 컨테이너
        val archive = HashMap<String, String>()
        for (entry in entries) {
            archive.putAll(mapOf(entry to entry))
        }
        entries.clear()
    }
}
