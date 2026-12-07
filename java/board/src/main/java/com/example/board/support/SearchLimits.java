package com.example.board.support;

/** 검색 기능 공통 제한값. */
public final class SearchLimits {

    public static final int MAX_KEYWORD_LENGTH = 50;
    public static final int MAX_RECENT = 5;

    private SearchLimits() {
        throw new IllegalStateException("상수 클래스는 생성할 수 없습니다");
    }
}
