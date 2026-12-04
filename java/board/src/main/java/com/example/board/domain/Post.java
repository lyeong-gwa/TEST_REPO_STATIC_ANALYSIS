package com.example.board.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 게시글.
 */
public class Post extends AbstractEntity {

    private Long id;
    private Long categoryId;
    private Long authorId;
    private String title;
    private String content;
    private PostStatus status;
    private int viewCount;
    private int likeCount;
    private boolean notice;
    private List<String> tags;

    public Post() {
        this.status = PostStatus.DRAFT;
        this.tags = new ArrayList<>();
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public PostStatus getStatus() {
        return status;
    }

    public void setStatus(PostStatus status) {
        this.status = status;
    }

    // [BadCode][OOP-08] getViewcount() 와 대소문자만 다른 메서드
    public int getViewCount() {
        return viewCount;
    }

    /** 구 목록 화면(JSP) 호환용. */
    public int getViewcount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public boolean isNotice() {
        // [BadCode][STY-02] 부정 연산자 ! 를 두 번 반복
        return !!notice;
    }

    public void setNotice(boolean notice) {
        this.notice = notice;
    }

    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public void setTags(List<String> tags) {
        // [BadCode][BLK-03] 의미 없는 독립 블록으로 감싼 대입
        {
            this.tags = new ArrayList<>(tags);
        }
    }

    public boolean isWrittenBy(Long memberId) {
        return Objects.equals(authorId, memberId);
    }

    /** 헤더(X-Member-Id) 로 받은 문자열 회원 ID 가 작성자인지 확인한다. */
    public boolean isWrittenByHeader(String memberIdHeader) {
        // [BadCode][TYP-04] Long 과 String 을 equals 로 비교 (항상 false)
        return authorId != null && authorId.equals(memberIdHeader);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Post)) {
            return false;
        }
        Post other = (Post) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
