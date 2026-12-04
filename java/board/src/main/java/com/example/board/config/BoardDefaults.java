package com.example.board.config;

/**
 * 게시판 공통 기본값 (레거시 모듈에서 옮겨 온 상수).
 */
// [BadCode][OOP-01] 상수만 담은 인터페이스 (Constants 인터페이스)
public interface BoardDefaults {

    String ADMIN_PATH_PATTERN = "/api/admin/**";
    String MEMBER_ID_HEADER = "X-Member-Id";
    int DEFAULT_PAGE = 1;
    int TITLE_MAX_LENGTH = 200;
    int CONTENT_MAX_LENGTH = 20000;
    int COMMENT_MAX_LENGTH = 1000;
    int SUMMARY_LENGTH = 80;
    int HOT_POST_VIEW_THRESHOLD = 100;
}
