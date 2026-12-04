package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 권한이 없는 작업을 시도했을 때.
 */
public class ForbiddenException extends BoardException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }

    @Override
    public String getErrorCode() {
        return ErrorCodes.FORBIDDEN;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
