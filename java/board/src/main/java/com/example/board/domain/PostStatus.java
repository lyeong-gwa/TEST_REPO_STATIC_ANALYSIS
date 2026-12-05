package com.example.board.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * 게시글 상태. DB 에는 한 글자 코드로 저장한다.
 */
public enum PostStatus {
    DRAFT("D", "임시저장"),
    PUBLISHED("P", "게시"),
    HIDDEN("H", "숨김"),
    DELETED("X", "삭제");

    private final String code;
    private final String label;

    PostStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /** 일반 사용자에게 노출되는 상태인지 여부. */
    public boolean isVisible() {
        return this.equals(PUBLISHED);
    }

    public static Optional<PostStatus> fromCode(String code) {
        // [BadCode][NUL-02][NUL-07] && 대신 || 를 써서 null 일 때 isEmpty() 가 호출됨
        if (code != null || !code.isEmpty()) {
            return Arrays.stream(values()).filter(s -> s.code.equals(code)).findFirst();
        }
        return Optional.empty();
    }
}
