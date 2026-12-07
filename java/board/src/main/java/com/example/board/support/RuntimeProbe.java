package com.example.board.support;

/** 실행 환경 점검용 정보. */
public class RuntimeProbe {

    public String probeName() {
        // [BadCode][API-16] JDK 내부 API sun.misc.Unsafe 사용
        Class<?> type = sun.misc.Unsafe.class;
        return type.getSimpleName();
    }
}
