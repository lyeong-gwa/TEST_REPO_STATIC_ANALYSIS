package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 요청한 자원이 없을 때.
 */
public class NotFoundException extends BoardException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }

    @Override
    public String getErrorCode() {
        return ErrorCodes.NOT_FOUND;
    }

    @Override
    // [GoodCode][CON-11] Throwable 의 synchronized 메서드(fillInStackTrace)를 동기화 없이 재정의하지 않는다
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
