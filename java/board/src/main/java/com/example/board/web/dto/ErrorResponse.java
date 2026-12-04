package com.example.board.web.dto;

import java.time.LocalDateTime;

/**
 * 오류 응답.
 *
 * @param code      오류 코드
 * @param message   메시지
 * @param timestamp 발생 시각
 */
public record ErrorResponse(String code, String message, LocalDateTime timestamp) {
}
