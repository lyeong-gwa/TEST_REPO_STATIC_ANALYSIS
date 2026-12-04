package com.example.board.config;

/**
 * API 오류 코드 (구 시스템과 호환되는 문자열 코드).
 */
// [BadCode][OOP-01] 상수 정의만을 위한 인터페이스
public interface ErrorCodes {

    String NOT_FOUND = "B404";
    String FORBIDDEN = "B403";
    String INVALID_INPUT = "B400";
    String DUPLICATE = "B409";
    String STORAGE = "B500";
}
