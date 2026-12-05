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
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }

    /** 자주 나는 업무 예외라 스택 트레이스 수집을 생략한다. */
    @Override
    // [BadCode][CON-11] synchronized 인 Throwable.fillInStackTrace() 를 synchronized 없이 재정의 (선언은 위 애너테이션부터)
    public Throwable fillInStackTrace() {
        return this;
    }
}
