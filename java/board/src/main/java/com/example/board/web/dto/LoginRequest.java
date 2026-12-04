package com.example.board.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 로그인 요청.
 *
 * @param loginId  로그인 ID
 * @param password 비밀번호
 */
public record LoginRequest(@NotBlank String loginId, @NotBlank String password) {
}
