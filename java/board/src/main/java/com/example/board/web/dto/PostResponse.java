package com.example.board.web.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.board.domain.Post;

/**
 * 게시글 상세 응답.
 *
 * @param id         게시글 ID
 * @param categoryId 분류 ID
 * @param authorId   작성자 ID
 * @param title      제목
 * @param content    본문
 * @param status     상태 이름
 * [BadCode][DOC-02] 이름이 바뀐 구성요소(viewCnt -> viewCount) 를 그대로 문서화
 * @param viewCnt    조회수 (반영 대기분 포함)
 * @param likeCount  좋아요 수
 * @param notice     공지 여부
 * @param tags       태그
 * @param createdAt  작성 시각
 * @param updatedAt  수정 시각
 */
public record PostResponse(Long id, Long categoryId, Long authorId, String title, String content, String status,
                           int viewCount, int likeCount, boolean notice, List<String> tags,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static PostResponse of(Post post, int viewCount) {
        return new PostResponse(post.getId(), post.getCategoryId(), post.getAuthorId(), post.getTitle(),
                post.getContent(), post.getStatus().name(), viewCount, post.getLikeCount(), post.isNotice(),
                post.getTags(), post.getCreatedAt(), post.getUpdatedAt());
    }
}
