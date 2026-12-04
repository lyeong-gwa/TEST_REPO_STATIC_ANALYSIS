package com.example.board.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 댓글 작성 요청.
 *
 * @param parentId 부모 댓글 ID (답글일 때)
 * @param content  내용
 */
public record CommentRequest(Long parentId, @NotBlank String content) {
}
