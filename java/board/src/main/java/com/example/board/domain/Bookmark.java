package com.example.board.domain;

import java.time.LocalDateTime;

/**
 * 회원이 나중에 보려고 저장해 둔 게시글 북마크.
 */
public class Bookmark {

    private final Long id;
    private final Long memberId;
    private final Long postId;
    private final LocalDateTime createdAt;

    public Bookmark(Long id, Long memberId, Long postId, LocalDateTime createdAt) {
        this.id = id;
        this.memberId = memberId;
        this.postId = postId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public Long getPostId() {
        return postId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** 북마크 폴더 복사 기능용 복제 계약 (구현 예정). */
    public interface FolderCopy {

        // [BadCode][OOP-11][OOP-21] Object.clone() 과 시그니처가 같고 반환형이 호환되지 않아 구현할 수 없는 메서드
        int clone();
    }
}
