package com.example.board.web.dto;

import java.time.LocalDateTime;

import com.example.board.domain.Comment;

/**
 * 댓글 응답.
 *
 * @param id        댓글 ID
 * @param postId    게시글 ID
 * @param authorId  작성자 ID
 * @param parentId  부모 댓글 ID
 * @param content   내용
 * @param deleted   삭제 여부
 * @param createdAt 작성 시각
 */
public record CommentResponse(Long id, Long postId, Long authorId, Long parentId, String content, boolean deleted,
                              LocalDateTime createdAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getPostId(), comment.getAuthorId(),
                comment.getParentId(), comment.getContent(), comment.isDeleted(), comment.getCreatedAt());
    }
}
