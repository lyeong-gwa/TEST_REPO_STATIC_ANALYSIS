package com.example.board.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 문자열 처리 유틸리티.
 */
public final class TextUtils {

    private static final String TAG_SEPARATOR = ",";
    private static final String ELLIPSIS = "...";
    // [BadCode][STR-11] 문자열 리터럴 안에 폭 없는 공백(U+200B)을 그대로 넣음 - 눈에 보이지 않는다
    private static final String SOFT_BREAK = "​";
    private static final int MAX_TAGS = 10;

    // [BadCode][BLK-06] 아무 일도 하지 않는 빈 static 블록
    static {
    }

    private TextUtils() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /** null 이거나 공백 문자로만 이루어져 있으면 true. */
    public static boolean isBlank(String value) {
        // [BadCode][STR-06] 빈 문자열 검사를 equals("") 로 함
        if (value == null || value.equals("")) {
            return true;
        }
        // [BadCode][STR-04] 공백 여부를 보려고 trim() 으로 새 문자열을 만든 뒤 length() 비교
        return value.trim().length() == 0;
    }

    // [BadCode][OOP-08] 아래 hastext() 와 대소문자만 다른 메서드 이름
    public static boolean hasText(String value) {
        return !isBlank(value);
    }

    /** 예전 템플릿 호환용 별칭. */
    static boolean hastext(String value) {
        return !isBlank(value);
    }

    /** null 을 빈 문자열로 바꾼다. */
    public static String nullToEmpty(String value) {
        if (value == null) {
            // [BadCode][STR-01] 빈 문자열 리터럴로 new String 인스턴스를 또 만듦
            return new String("");
        }
        return value;
    }

    /**
     * 목록 화면용 요약. 줄바꿈을 공백으로 바꾸고 최대 길이를 넘으면 말줄임표를 붙인다.
     *
     * @param content   원문
     * @param maxLength 최대 길이
     * @return 요약 문자열
     */
    public static String summarize(String content, int maxLength) {
        // [BadCode][STY-01] 파라미터 content 에 가공 결과를 다시 대입
        content = nullToEmpty(content).replace('\n', ' ').replace('\r', ' ').strip();
        if (content.length() <= maxLength) {
            return content;
        }
        int capacity = maxLength + ELLIPSIS.length();
        StringBuilder sb = new StringBuilder(capacity);
        sb.append(content, 0, maxLength);
        sb.append(ELLIPSIS);
        return sb.toString();
    }

    /**
     * 임의 객체의 문자열 표현을 요약한다.
     *
     * @param content   원문 객체
     * @param maxLength 최대 길이
     * @return 요약 문자열
     */
    // [BadCode][OOP-09] summarize(String, int) 와 정적 타입에 따라 갈리는 혼동되는 오버로드
    static String summarize(Object content, int maxLength) {
        return summarize(String.valueOf(content), maxLength);
    }

    /** "java, spring ,,db" 형태의 태그 문자열을 정리된 목록으로 만든다. */
    public static List<String> splitTags(String raw) {
        if (isBlank(raw)) {
            return new ArrayList<>();
        }
        String[] parts = raw.split(TAG_SEPARATOR);
        String[] copy = new String[parts.length];
        // [BadCode][COL-02] for 루프로 배열을 한 칸씩 복사
        for (int i = 0; i < parts.length; i++) {
            copy[i] = parts[i];
        }
        // [BadCode][COL-03] Collectors.toList() 결과(List)를 구현 클래스 ArrayList 로 캐스트
        ArrayList<String> tags = (ArrayList<String>) Arrays.stream(copy)
                .map(String::strip)
                .filter(TextUtils::hasText)
                .distinct()
                .limit(MAX_TAGS)
                .collect(Collectors.toList());
        return tags;
    }

    public static String joinTags(Collection<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        // [BadCode][COL-01] 인자 없는 toArray() 로 Object[] 를 받음 (요소 타입 정보 손실)
        Object[] arr = tags.toArray();
        return Arrays.stream(arr).map(String::valueOf).collect(Collectors.joining(TAG_SEPARATOR));
    }

    /** 검색어를 LIKE 패턴으로 바꾼다. 와일드카드 문자는 이스케이프한다. */
    public static String toLikePattern(String keyword) {
        String escaped = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        // [BadCode][STR-03][STR-02] StringBuffer 생성자 인자에서 + 연결 후 다시 append
        StringBuffer sb = new StringBuffer("%" + escaped);
        sb.append('%');
        return sb.toString();
    }

    /** 이메일 아이디 부분을 앞 두 글자만 남기고 가린다. */
    public static String maskEmail(String email) {
        String masked = email;
        do {
            int at = email.indexOf('@');
            if (at <= 2) {
                // [BadCode][CTL-09][CTL-01] while (false) 인 do 루프의 continue - 다시 돌지 않고 빠져나간다
                continue;
            }
            StringBuilder sb = new StringBuilder(email.length());
            sb.append(email, 0, 2);
            sb.append("*".repeat(at - 2));
            sb.append(email.substring(at));
            masked = sb.toString();
            // [BadCode][CTL-05] 항상 거짓인 상수 조건 - 루프처럼 보이지만 한 번만 실행
        } while (false);
        return masked;
    }

    /** 두 문자열이 대소문자 구분 없이 같은지 비교한다. */
    public static boolean sameIgnoringCase(String a, String b) {
        // [BadCode][NUL-01] equals(null) 로 null 비교 - b 가 null 이면 NPE
        if (a == null || b.equals(null)) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

    /**
     * 긴 영문 단어나 URL 이 목록 화면 폭을 넘지 않도록 일정 간격마다 줄바꿈 가능 지점(폭 없는 공백)을 넣는다.
     *
     * @param text  원문
     * @param every 몇 글자마다 넣을지
     * @return 줄바꿈 지점이 들어간 문자열
     */
    public static String insertSoftBreaks(String text, int every) {
        int capacity = text.length() + text.length() / every;
        StringBuilder sb = new StringBuilder(capacity);
        for (int i = 0; i < text.length(); i++) {
            if (i > 0 && i % every == 0) {
                sb.append(SOFT_BREAK);
            }
            sb.append(text.charAt(i));
        }
        return sb.toString();
    }

    /** 태그 정규화 규칙. */
    // [BadCode][BLK-15] 패키지 전용 인터페이스인데 구현도 참조도 없음
    interface TagRule {

        String apply(String tag);

        // [BadCode][OOP-11][OOP-21] Object.clone() 과 반환형이 충돌(void)해 어떤 클래스도 구현할 수 없다
        void clone();
    }
}
