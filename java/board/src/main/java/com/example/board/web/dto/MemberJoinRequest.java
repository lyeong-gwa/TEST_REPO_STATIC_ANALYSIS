package com.example.board.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 회원 가입 요청.
 *
 * @param loginId  로그인 ID
 * @param password 비밀번호
 * @param nickname 별명
 * @param email    이메일
 */
public record MemberJoinRequest(
        @NotBlank @Size(min = 4, max = 20) String loginId,
        @NotBlank @Size(min = 8, max = 64) String password,
        @NotBlank @Size(max = 20) String nickname,
        @NotBlank @Email String email) {
}
