package com.example.board.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * JDBC 타입 변환 도우미.
 */
final class JdbcSupport {

    private JdbcSupport() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    static LocalDateTime toLocal(Timestamp ts) {
        if (ts == null) {
            return null;
        }
        return ts.toLocalDateTime();
    }

    static Timestamp toTimestamp(LocalDateTime time) {
        if (time == null) {
            return null;
        }
        return Timestamp.valueOf(time);
    }
}
