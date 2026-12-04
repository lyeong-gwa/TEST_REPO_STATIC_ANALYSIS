package com.example.board.support;

import java.util.regex.Pattern;

/**
 * 게시글/댓글 본문 정리. 저장 전 태그를 제거하고 출력 전 HTML 이스케이프를 한다.
 */
public final class HtmlSanitizer {

    private static final Pattern TAG = Pattern.compile("<[^>]*>");
    // [GoodCode][BLK-06] 빈 static 블록 없이 패턴은 필드 선언에서 바로 컴파일
    private static final Pattern SCRIPT_BLOCK = Pattern.compile("(?is)<script.*?</script>");

    private HtmlSanitizer() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /** script 블록과 모든 태그를 제거한다. */
    public static String stripTags(String html) {
        if (html == null) {
            return "";
        }
        String withoutScript = SCRIPT_BLOCK.matcher(html).replaceAll("");
        String withoutTags = TAG.matcher(withoutScript).replaceAll("");
        // [BadCode][STR-08] 정규식이 아닌 단순 문자열을 replaceAll 로 치환
        return withoutTags.replaceAll("javascript", "");
    }

    /** HTML 특수문자를 엔티티로 바꾼다. */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /** 연속된 공백을 하나로 줄인다. */
    public static String collapseWhitespace(String text) {
        return text.replaceAll("\\s+", " ").strip();
    }
}
