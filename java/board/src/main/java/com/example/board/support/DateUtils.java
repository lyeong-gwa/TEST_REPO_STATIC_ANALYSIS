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
    private static final String[] WEEKDAY_LABELS = {"월", "화", "수", "목", "금", "토", "일"};
    private static final long MINUTES_PER_HOUR = 60;
    private static final long HOURS_PER_DAY = 24;
    private static final long MINUTES_PER_DAY = 1440;

    private static DateTimeFormatter monthFormat;

    private DateUtils() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    public static String formatDate(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        // [BadCode][STR-10] 형식 지정자는 하나인데 인자를 두 개 넘김 (두 번째 인자는 무시됨)
        return String.format("%s", DATE.format(time), DATE_TIME.format(time));
    }

    public static String formatDateTime(LocalDateTime time) {
        return time == null ? "" : DATE_TIME.format(time);
    }

    /** "yyyy-MM" 월 표시. */
    public static String formatMonth(LocalDate day) {
        return monthFormatter().format(day);
    }

    static DateTimeFormatter monthFormatter() {
        if (monthFormat == null) {
            // [BadCode][CON-01] volatile 이 아닌 static 필드를 더블 체크 락킹으로 지연 초기화
            synchronized (DateUtils.class) {
                if (monthFormat == null) {
                    // [BadCode][CON-13] 필드에 먼저 대입해 다른 스레드에 공개한 뒤 로케일을 다시 설정함
                    monthFormat = DateTimeFormatter.ofPattern("yyyy-MM");
                    monthFormat = monthFormat.withLocale(Locale.KOREA);
                }
            }
        }
        return monthFormat;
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
        if (minutes < MINUTES_PER_HOUR)
            label.append(minutes).append("분");
        else
            // [BadCode][STY-03] 중괄호 없는 else 본문 - 다음 줄도 else 에 속한 것처럼 들여쓰기됨
            label.append(hours).append("시간");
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
        // [BadCode][STR-09] %d 가 두 개인데 인자는 하나 - 호출 시 MissingFormatArgumentException
        return String.format("%d분 %d초", elapsed.toMinutes());
    }

    /**
     * 하루를 네 구간으로 나눈 시작 시각들 (00시, 06시, 12시, 18시). 시간대별 통계 차트에 쓴다.
     *
     * @param day 기준 일자
     * @return 구간 시작 시각 목록
     */
    public static List<LocalDateTime> quarterStarts(LocalDate day) {
        List<LocalDateTime> starts = new ArrayList<>();
        // [BadCode][CTL-04] float 카운터로 반복 (0.25 씩 누적)
        for (float f = 0f; f < 1f; f += 0.25f) {
            starts.add(day.atStartOfDay().plusMinutes((long) (f * MINUTES_PER_DAY)));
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
        // [BadCode][COL-15] 1~7 인 요일 값을 0 부터 시작하는 인덱스로 그대로 사용 - 일요일(7)이면 범위를 벗어남
        return labels[dayOfWeek];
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
        // [BadCode][EXC-04] NumberFormatException 을 잡지 않는 parseInt
        return Integer.parseInt(text.strip());
    }

    /** "yyyyMMdd" 형태의 레거시 일자 코드를 해석한다. */
    public static Optional<LocalDate> parseCompactDate(String code) {
        if (code == null || code.length() != 8) {
            return Optional.empty();
        }
        try {
            // [BadCode][NUM-05] Integer.valueOf(..).intValue() - 불필요한 Wrapper 객체 생성
            int year = Integer.valueOf(code.substring(0, 4)).intValue();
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
