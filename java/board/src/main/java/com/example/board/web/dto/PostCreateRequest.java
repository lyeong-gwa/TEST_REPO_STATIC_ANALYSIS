package com.example.board.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 게시글 작성 요청.
 *
 * @param categoryId 분류 ID
 * @param title      제목
 * @param content    본문
 * @param tags       태그 ("a,b,c", 선택)
 */
public record PostCreateRequest(@NotNull Long categoryId, @NotBlank String title, @NotBlank String content,
                                String tags) {
}
