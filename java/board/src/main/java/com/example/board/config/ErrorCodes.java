package com.example.board.config;

/**
 * API 오류 코드 (구 시스템과 호환되는 문자열 코드).
 */
// [GoodCode][OOP-01] 생성할 수 없는 final 클래스의 static final 상수로 정의
public final class ErrorCodes {

    public static final String NOT_FOUND = "B404";
    public static final String FORBIDDEN = "B403";
    public static final String INVALID_INPUT = "B400";
    public static final String DUPLICATE = "B409";
    public static final String STORAGE = "B500";

    private ErrorCodes() {
        throw new IllegalStateException("상수 클래스는 생성할 수 없습니다");
    }
}
