package com.example.board.legacy;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 구 배포본(자바 8)의 일자 코드 검사. 원본 그대로 release 8 로 컴파일한다.
 */
public final class LegacyDates {

    private static final String COMPACT_PATTERN = "yyyyMMdd";

    private LegacyDates() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /**
     * "yyyyMMdd" 형태의 일자 코드인지 확인한다.
     *
     * @param code 일자 코드
     * @return 해석할 수 있으면 true
     */
    public static boolean isCompactDate(String code) {
        try {
            Date parsed = strictFormat().parse(code);
            return parsed != null;
        } catch (ParseException e) {
            return false;
        }
    }

    // [GoodCode][STY-16] 의미 있는 메서드 이름 사용
    private static SimpleDateFormat strictFormat() {
        SimpleDateFormat format = new SimpleDateFormat(COMPACT_PATTERN);
        format.setLenient(false);
        return format;
    }
}
