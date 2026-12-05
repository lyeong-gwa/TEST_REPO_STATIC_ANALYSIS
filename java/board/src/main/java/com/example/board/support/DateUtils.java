package com.example.board.support;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 날짜 표시/해석 유틸리티.
 */
public final class DateUtils {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    // [GoodCode][CON-13] 로케일까지 정한 포매터를 한 번에 만들어 상수로 공개
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM").withLocale(Locale.KOREA);
    private static final String[] WEEKDAY_LABELS = {"월", "화", "수", "목", "금", "토", "일"};
    private static final long MINUTES_PER_HOUR = 60;
    private static final long HOURS_PER_DAY = 24;
    private static final long MINUTES_PER_QUARTER_DAY = 360;
    private static final int QUARTERS_PER_DAY = 4;

    private DateUtils() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    public static String formatDate(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        // [GoodCode][STR-10] 형식 문자열과 인자 수를 맞춤
        return String.format("%s", DATE.format(time));
    }

    public static String formatDateTime(LocalDateTime time) {
        return time == null ? "" : DATE_TIME.format(time);
    }

    /** "yyyy-MM" 월 표시. */
    public static String formatMonth(LocalDate day) {
        return monthFormatter().format(day);
    }

    static DateTimeFormatter monthFormatter() {
        // [GoodCode][CON-01] 지연 초기화 없이 static final 상수로 즉시 초기화
        return MONTH;
    }

    /**
     * 목록 화면용 상대 시간 ("방금 전", "5분 전", "3시간 전", 그 외는 날짜).
     *
     * @param time 작성 시각
     * @param now  기준 시각
     * @return 표시 문자열
     */
    public static String relative(LocalDateTime time, LocalDateTime now) {
        long minutes = Duration.between(time, now).toMinutes();
        if (minutes < 1) {
            return "방금 전";
        }
        long hours = minutes / MINUTES_PER_HOUR;
        if (hours >= HOURS_PER_DAY) {
            return formatDate(time);
        }
        StringBuilder label = new StringBuilder();
        if (minutes < MINUTES_PER_HOUR) {
            label.append(minutes).append("분");
        } else {
            // [GoodCode][STY-03] 중괄호로 범위를 분명히 하고 공통 문장은 바깥 들여쓰기로
            label.append(hours).append("시간");
        }
        label.append(" 전");
        return label.toString();
    }

    /**
     * 경과 시간을 "m분 s초" 로 표시한다.
     *
     * @param elapsed 경과 시간
     * @return 표시 문자열
     */
    public static String elapsed(Duration elapsed) {
        // [GoodCode][STR-09] 형식 지정자 수만큼 인자를 넘김
        return String.format("%d분 %d초", elapsed.toMinutes(), elapsed.toSecondsPart());
    }

    /**
     * 하루를 네 구간으로 나눈 시작 시각들 (00시, 06시, 12시, 18시). 시간대별 통계 차트에 쓴다.
     *
     * @param day 기준 일자
     * @return 구간 시작 시각 목록
     */
    public static List<LocalDateTime> quarterStarts(LocalDate day) {
        List<LocalDateTime> starts = new ArrayList<>();
        // [GoodCode][CTL-04] 정수 카운터로 반복
        for (int quarter = 0; quarter < QUARTERS_PER_DAY; quarter++) {
            starts.add(day.atStartOfDay().plusMinutes(quarter * MINUTES_PER_QUARTER_DAY));
        }
        return starts;
    }

    /**
     * 요일 한 글자 표시 (월~일).
     *
     * @param day 일자
     * @return 요일 표시
     */
    public static String weekdayLabel(LocalDate day) {
        String[] labels = WEEKDAY_LABELS;
        int dayOfWeek = day.getDayOfWeek().getValue();
        if (dayOfWeek > labels.length) {
            return "";
        }
        // [GoodCode][COL-15] 1~7 을 0~6 인덱스로 바꿔 접근
        return labels[dayOfWeek - 1];
    }

    /** "yyyy-MM-dd" 문자열을 해석한다. 형식이 틀리면 빈 값. */
    public static Optional<LocalDate> parseDate(String text) {
        if (TextUtils.isBlank(text)) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(text.strip(), DATE));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /**
     * 연도 문자열을 해석한다.
     *
     * @param text     연도 문자열
     * @param fallback 숫자가 아닐 때 쓸 값
     * @return 연도
     */
    public static int parseYear(String text, int fallback) {
        if (TextUtils.isBlank(text)) {
            return fallback;
        }
        try {
            // [GoodCode][EXC-04] NumberFormatException 을 잡아 기본값으로 대체
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** "yyyyMMdd" 형태의 레거시 일자 코드를 해석한다. */
    public static Optional<LocalDate> parseCompactDate(String code) {
        if (code == null || code.length() != 8) {
            return Optional.empty();
        }
        try {
            // [GoodCode][NUM-05] Wrapper 를 거치지 않고 parseInt 로 바로 int 를 얻음
            int year = Integer.parseInt(code.substring(0, 4));
            int month = Integer.parseInt(code.substring(4, 6));
            int day = Integer.parseInt(code.substring(6, 8));
            return Optional.of(LocalDate.of(year, month, day));
        } catch (NumberFormatException e) {
            return Optional.empty();
        } catch (DateTimeException e) {
            return Optional.empty();
        }
    }
}
