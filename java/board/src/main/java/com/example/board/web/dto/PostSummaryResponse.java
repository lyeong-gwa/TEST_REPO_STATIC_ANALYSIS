package com.example.board.web.dto;

import java.time.LocalDateTime;

import com.example.board.config.BoardDefaults;
import com.example.board.domain.Post;
import com.example.board.support.DateUtils;
import com.example.board.support.TextUtils;

/**
 * 게시글 목록 한 줄.
 *
 * @param id        게시글 ID
 * @param title     제목
 * @param summary   본문 요약
 * @param viewCount 조회수
 * @param likeCount 좋아요 수
 * @param notice    공지 여부
 * @param written   작성 시각 표시 문자열
 */
public record PostSummaryResponse(Long id, String title, String summary, int viewCount, int likeCount,
                                  boolean notice, String written) {

    public static PostSummaryResponse of(Post post, LocalDateTime now) {
        return new PostSummaryResponse(post.getId(), post.getTitle(),
                TextUtils.summarize(post.getContent(), BoardDefaults.SUMMARY_LENGTH), post.getViewCount(),
                post.getLikeCount(), post.isNotice(), DateUtils.relative(post.getCreatedAt(), now));
    }
}
