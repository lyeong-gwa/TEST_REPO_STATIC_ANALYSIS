package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 이미 존재하는 값(로그인 ID 등)으로 생성하려 할 때.
 */
public class DuplicateException extends BoardException {

    private static final long serialVersionUID = 1L;

    public DuplicateException(String message) {
        super(message);
    }

    @Override
    public String getErrorCode() {
        return ErrorCodes.DUPLICATE;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
