package com.example.board.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 게시글 수정 요청.
 *
 * @param title   제목
 * @param content 본문
 * @param tags    태그 ("a,b,c", 선택)
 */
public record PostUpdateRequest(@NotBlank String title, @NotBlank String content, String tags) {
}
