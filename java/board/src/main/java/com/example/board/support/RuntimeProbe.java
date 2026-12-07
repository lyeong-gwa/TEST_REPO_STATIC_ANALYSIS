package com.example.board.support;

/** 실행 환경 점검용 정보. */
public class RuntimeProbe {

    public String probeName() {
        // [GoodCode][API-16] 표준 API 사용
        Class<?> type = java.util.concurrent.ConcurrentHashMap.class;
        return type.getSimpleName();
    }
}
