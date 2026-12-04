package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 게시판 업무 예외의 공통 부모. 하위 클래스가 HTTP 상태와 오류 코드를 정한다.
 */
// [BadCode][OOP-01][OOP-02] 상수 인터페이스를 구현하고, 추상 메서드가 하나도 없는 abstract 클래스
public abstract class BoardException extends RuntimeException implements ErrorCodes {

    private static final long serialVersionUID = 1L;

    protected BoardException(String message) {
        super(message);
    }

    protected BoardException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * API 오류 코드. 하위 클래스가 바꾸지 않으면 입력 오류로 본다.
     *
     * @return ErrorCodes 의 값
     */
    public String getErrorCode() {
        return INVALID_INPUT;
    }

    /**
     * 응답 HTTP 상태.
     *
     * @return HTTP 상태
     */
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
