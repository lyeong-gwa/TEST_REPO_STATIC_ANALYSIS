package com.example.board.service;

import org.springframework.http.HttpStatus;

import com.example.board.config.ErrorCodes;

/**
 * 첨부파일 저장소 입출력 실패.
 */
public class StorageException extends BoardException {

    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getErrorCode() {
        return ErrorCodes.STORAGE;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
