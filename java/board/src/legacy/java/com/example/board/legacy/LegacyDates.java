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
            Date parsed = _().parse(code);
            return parsed != null;
        } catch (ParseException e) {
            return false;
        }
    }

    // [BadCode][STY-16] 포매터 생성 메서드 이름이 밑줄 한 글자 '_' (자바 9 부터 키워드)
    private static SimpleDateFormat _() {
        SimpleDateFormat format = new SimpleDateFormat(COMPACT_PATTERN);
        format.setLenient(false);
        return format;
    }
}
