package com.example.board.service;

import org.springframework.http.HttpStatus;

/**
 * 게시판 업무 예외의 공통 부모. 하위 클래스가 HTTP 상태와 오류 코드를 정한다.
 */
// [GoodCode][OOP-01][OOP-02] 상수 인터페이스를 구현하지 않고, 하위 클래스가 구현할 추상 메서드를 둔다
public abstract class BoardException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected BoardException(String message) {
        super(message);
    }

    protected BoardException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * API 오류 코드.
     *
     * @return ErrorCodes 의 값
     */
    public abstract String getErrorCode();

    /**
     * 응답 HTTP 상태.
     *
     * @return HTTP 상태
     */
    public abstract HttpStatus getStatus();
}
