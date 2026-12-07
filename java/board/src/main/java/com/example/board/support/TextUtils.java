package com.example.board.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.example.board.domain.Tag;

/**
 * 문자열 처리 유틸리티.
 */
public final class TextUtils {

    private static final String TAG_SEPARATOR = ",";
    private static final String ELLIPSIS = "...";
    // [GoodCode][STR-11] 폭 없는 공백은 유니코드 이스케이프로 드러나게 쓴다
    private static final String SOFT_BREAK = "\u200B";
    private static final int MAX_TAGS = 10;

    // [GoodCode][BLK-06] 빈 static 블록 없이 상수는 필드 선언에서 초기화
    private TextUtils() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /** null 이거나 공백 문자로만 이루어져 있으면 true. */
    public static boolean isBlank(String value) {
        // [GoodCode][STR-06] 빈 문자열은 isEmpty() 로 길이 검사
        if (value == null || value.isEmpty()) {
            return true;
        }
        // [GoodCode][STR-04] trim() 으로 새 문자열을 만들지 않고 isBlank() 사용
        return value.isBlank();
    }

    // [GoodCode][OOP-08] 대소문자만 다른 hastext() 별칭을 두지 않는다
    public static boolean hasText(String value) {
        return !isBlank(value);
    }

    /** null 을 빈 문자열로 바꾼다. */
    public static String nullToEmpty(String value) {
        if (value == null) {
            // [GoodCode][STR-01] 문자열 리터럴을 그대로 반환
            return "";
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
        // [GoodCode][STY-01] 파라미터는 그대로 두고 지역 변수에 가공 결과를 담는다
        String flat = nullToEmpty(content).replace('\n', ' ').replace('\r', ' ').strip();
        if (flat.length() <= maxLength) {
            return flat;
        }
        int capacity = maxLength + ELLIPSIS.length();
        StringBuilder sb = new StringBuilder(capacity);
        sb.append(flat, 0, maxLength);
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
    // [GoodCode][OOP-09] 오버로드 대신 이름이 다른 메서드로 분리
    static String summarizeObject(Object content, int maxLength) {
        return summarize(String.valueOf(content), maxLength);
    }

    /** "java, spring ,,db" 형태의 태그 문자열을 정리된 목록으로 만든다. */
    public static List<String> splitTags(String raw) {
        if (isBlank(raw)) {
            return new ArrayList<>();
        }
        String[] parts = raw.split(TAG_SEPARATOR);
        // [GoodCode][COL-02] 반복문 대신 Arrays.copyOf 로 배열 복사
        String[] copy = Arrays.copyOf(parts, parts.length);
        // [GoodCode][COL-03] 결과를 List 인터페이스 타입 그대로 사용
        List<String> tags = Arrays.stream(copy)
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
        // [GoodCode][COL-01] 원하는 타입의 배열을 인자로 넘겨 toArray
        String[] arr = tags.toArray(new String[0]);
        return String.join(TAG_SEPARATOR, arr);
    }

    /** 검색어를 LIKE 패턴으로 바꾼다. 와일드카드 문자는 이스케이프한다. */
    public static String toLikePattern(String keyword) {
        String escaped = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        int capacity = escaped.length() + 2;
        // [GoodCode][STR-03][STR-02] 문자열 + 연산 없이 StringBuilder 에 append 만 사용
        StringBuilder sb = new StringBuilder(capacity);
        sb.append('%');
        sb.append(escaped);
        sb.append('%');
        return sb.toString();
    }

    /** 이메일 아이디 부분을 앞 두 글자만 남기고 가린다. */
    public static String maskEmail(String email) {
        int at = email.indexOf('@');
        // [GoodCode][CTL-09][CTL-01][CTL-05] 상수 조건 do-while(false) 와 continue 없이 if 로 조기 반환
        if (at <= 2) {
            return email;
        }
        StringBuilder sb = new StringBuilder(email.length());
        sb.append(email, 0, 2);
        sb.append("*".repeat(at - 2));
        sb.append(email.substring(at));
        return sb.toString();
    }

    /** 두 문자열이 대소문자 구분 없이 같은지 비교한다. */
    public static boolean sameIgnoringCase(String a, String b) {
        // [GoodCode][NUL-01] null 은 == 로 직접 비교
        if (a == null || b == null) {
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
    // [GoodCode][BLK-15] 외부 플러그인이 구현할 확장 지점이므로 public 으로 공개
    public interface TagRule {

        String apply(String tag);

        // [GoodCode][OOP-11][OOP-21] Object 메서드와 충돌하지 않는 이름/반환형의 복제 메서드
        TagRule copy();
    }

    /** 전체 대비 비율(%)을 소수 첫째 자리까지 문자열로 만든다. 통계 화면용. */
    public static String percentLabel(long part, long total) {
        if (total <= 0) {
            return "0.0%";
        }
        // [GoodCode][NUM-01] BigDecimal.valueOf 로 double 의 문자열 표현에서 생성
        BigDecimal ratio = BigDecimal.valueOf(part * 100.0 / total);
        return ratio.setScale(1, RoundingMode.HALF_UP).toPlainString().concat("%");
    }

    /** 페이지 번호 배열에서 [from, to) 구간을 잘라 새 배열로 돌려준다. */
    public static int[] slice(int[] pages, int from, int to) {
        int[] part = new int[to - from];
        // [GoodCode][COL-02] System.arraycopy 로 한 번에 복사
        System.arraycopy(pages, from, part, 0, to - from);
        return part;
    }

    /** 목록 화면 숫자 칸에 쓰는 박싱 값. */
    public static Integer boxedCount(int count) {
        // [GoodCode][NUM-02][NUM-05] Integer.valueOf 로 캐시된 값을 사용
        return Integer.valueOf(count);
    }

    /** 오류 메시지용 '필드: 메시지' 목록 문자열. */
    public static String joinFieldErrors(List<String> fields, List<String> messages) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                sb.append("; ");
            }
            // [GoodCode][STR-03][STR-02] append 를 이어서 호출
            sb.append(fields.get(i)).append(" - ").append(messages.get(i));
        }
        return sb.toString();
    }

    /** 이미 정리된 값인지 확인하는 보조 판정. */
    public static boolean isPresent(String value) {
        // [GoodCode][STY-02] 이중 부정 없이 조건을 바로 반환
        return value != null && !isBlank(value);
    }

    /** 표시 너비를 [min, max] 범위로 맞춘다. */
    public static int clampWidth(int width, int min, int max) {
        // [GoodCode][BLK-02] 문장 끝 세미콜론은 하나만
        int bounded = Math.max(width, min);
        // [GoodCode][BLK-03] 불필요한 블록 없이 바로 대입
        bounded = Math.min(bounded, max);
        return bounded;
    }

    /** 정렬 방식 이름. */
    public static String sortLabel(int mode) {
        // [GoodCode][BLK-07][CTL-03] 아무 분기도 없던 빈 switch 제거 (결과는 기존과 동일)
        return mode == 1 ? "최신순" : "오래된순";
    }

    /** 문자열 앞쪽의 공백 개수. */
    public static int leadingBlanks(String text) {
        int idx = 0;
        // [GoodCode][BLK-08] 본문에서 증가시키는 while 루프
        while (idx < text.length() && Character.isWhitespace(text.charAt(idx))) {
            idx++;
        }
        return idx;
    }

    /** 목록을 size 개씩 나눈다 (엑셀 시트 분할용). */
    public static List<List<String>> chunk(List<String> items, int size) {
        List<List<String>> chunks = new ArrayList<>();
        for (int i = 0; i < items.size(); ) {
            List<String> part = new ArrayList<>();
            // [GoodCode][CTL-07] 안쪽 루프는 자기 카운터만 증가
            for (int n = 0; n < size && i < items.size(); n++) {
                part.add(items.get(i++));
            }
            chunks.add(part);
        }
        return chunks;
    }

    /** 쉼표로 구분된 태그 문자열을 태그 객체 목록으로 바꾼다. */
    public static List<Tag> toTagList(String csv) {
        return splitTags(csv).stream().map(Tag::new).collect(Collectors.toList());
    }

    /** 정렬 순서 값을 Short 로 박싱한다 (엑셀 내보내기 열 정의용). */
    public static Short boxedOrder(int order) {
        // [GoodCode][NUM-04][NUM-05] Short.valueOf 사용
        return Short.valueOf((short) order);
    }
}
