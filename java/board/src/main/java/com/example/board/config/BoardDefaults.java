package com.example.board.config;

/**
 * 게시판 공통 기본값 (레거시 모듈에서 옮겨 온 상수).
 */
// [GoodCode][OOP-01] 상수는 생성할 수 없는 final 클래스의 static final 필드로 둔다
public final class BoardDefaults {

    public static final String ADMIN_PATH_PATTERN = "/api/admin/**";
    public static final String MEMBER_ID_HEADER = "X-Member-Id";
    public static final int DEFAULT_PAGE = 1;
    public static final int TITLE_MAX_LENGTH = 200;
    public static final int CONTENT_MAX_LENGTH = 20000;
    public static final int COMMENT_MAX_LENGTH = 1000;
    public static final int SUMMARY_LENGTH = 80;
    public static final int HOT_POST_VIEW_THRESHOLD = 100;

    private BoardDefaults() {
        throw new IllegalStateException("상수 클래스는 생성할 수 없습니다");
    }
}
