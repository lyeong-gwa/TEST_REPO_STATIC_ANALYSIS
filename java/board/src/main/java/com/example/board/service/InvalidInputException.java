package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 입력 값 검증 실패.
 */
public class InvalidInputException extends BoardException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    @Override
    public String getErrorCode() {
        return ErrorCodes.INVALID_INPUT;
    }

    @Override
    // [GoodCode][CON-11] Throwable 의 synchronized 메서드(fillInStackTrace)를 동기화 없이 재정의하지 않는다
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
