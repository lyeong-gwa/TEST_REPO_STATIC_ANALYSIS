package com.example.board.domain;

import java.util.Objects;

/**
 * 댓글. parentId 가 있으면 대댓글이다.
 */
public class Comment extends AbstractEntity {

    private Long id;
    private Long postId;
    private Long authorId;
    private Long parentId;
    private String content;
    // [GoodCode][OOP-06] 필드는 클래스 상단에 모아 선언
    private boolean deleted;

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public boolean isReply() {
        return parentId != null;
    }

    @Override
    // [GoodCode][OOP-23] 인자 타입을 먼저 확인
    public boolean equals(Object o) {
        if (!(o instanceof Comment)) {
            return false;
        }
        Comment other = (Comment) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
