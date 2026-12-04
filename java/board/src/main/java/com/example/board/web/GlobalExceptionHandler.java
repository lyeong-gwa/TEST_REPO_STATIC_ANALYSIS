package com.example.board.web;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.board.config.ErrorCodes;
import com.example.board.service.BoardException;
import com.example.board.service.NotFoundException;
import com.example.board.web.dto.ErrorResponse;

import jakarta.annotation.PostConstruct;

/**
 * 예외를 공통 오류 응답으로 바꾼다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    // [GoodCode][BLK-01] 초기화 메서드에 실제 동작(시작 로그)을 둔다 (선언은 여기 @PostConstruct 부터 시작)
    @PostConstruct
    public void init() {
        log.info("전역 예외 처리기 준비 완료");
    }

    @ExceptionHandler(BoardException.class)
    public ResponseEntity<ErrorResponse> handleBoard(BoardException e) {
        // [BadCode][TYP-02] BoardException 은 항상 RuntimeException 이므로 의미 없는 instanceof
        if (e instanceof RuntimeException && e.getStatus().is5xxServerError()) {
            log.error("처리 실패: {}", e.getMessage(), e);
        }
        // [BadCode][CTL-05] 항상 참인 조건문
        if (true) {
            log.debug("업무 예외: code={}, message={}", e.getErrorCode(), e.getMessage());
        }
        if (e instanceof NotFoundException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(e.getErrorCode(), e.getMessage()));
        }
        if (HttpStatus.NOT_FOUND.equals(e.getStatus())) {
            // [BadCode][TYP-03] 위에서 NotFoundException 이 아님이 확인된 e 를 NotFoundException 으로 캐스트
            NotFoundException notFound = (NotFoundException) e;
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(notFound.getErrorCode(), notFound.getMessage()));
        }
        return ResponseEntity.status(e.getStatus()).body(body(e.getErrorCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        StringBuilder sb = new StringBuilder();
        for (FieldError fe : e.getBindingResult().getFieldErrors()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            // [BadCode][STR-03][STR-02] StringBuilder.append 안에서 + 로 문자열을 이어 붙임
            sb.append(fe.getField() + ": " + fe.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(body(ErrorCodes.INVALID_INPUT, sb.toString()));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException e) {
        String message = e.getHeaderName();
        // [BadCode][STR-02] String 에 += 로 문자열을 덧붙임
        message += " 헤더가 필요합니다";
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body(ErrorCodes.FORBIDDEN, message));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException e) {
        // [BadCode][STR-07][STR-02] 이어 붙인 문자열 사이에 공백이 빠짐 ("connection" + "pool")
        log.error("DB access failed, check the connection" +
                "pool settings", e);
        // [BadCode][STR-01] 문자열 리터럴로 new String(..) 생성
        String message = new String("일시적인 오류입니다. 잠시 후 다시 시도하세요");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body(ErrorCodes.STORAGE, message));
    }

    private ErrorResponse body(String code, String message) {
        return new ErrorResponse(code, message, LocalDateTime.now(clock));
    }
}
