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

    // [GoodCode][OOP-08] 대소문자만 다른 중복 getter 를 두지 않는다
    public int getViewCount() {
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
        // [GoodCode][STY-02] 값을 그대로 반환
        return notice;
    }

    public void setNotice(boolean notice) {
        this.notice = notice;
    }

    // [GoodCode][OOP-20] 읽기 전용 뷰를 돌려주고 변경은 setTags 로만 한다
    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public void setTags(List<String> tags) {
        // [GoodCode][BLK-03] 불필요한 블록 없이 바로 대입
        this.tags = new ArrayList<>(tags);
    }

    public boolean isWrittenBy(Long memberId) {
        // [GoodCode][TYP-08][TYP-01] 값 비교는 Objects.equals 로
        return Objects.equals(authorId, memberId);
    }

    /** 헤더(X-Member-Id) 로 받은 문자열 회원 ID 가 작성자인지 확인한다. */
    public boolean isWrittenByHeader(String memberIdHeader) {
        // [GoodCode][TYP-04] 같은 타입(String) 끼리 비교
        return authorId != null && String.valueOf(authorId).equals(memberIdHeader);
    }

    @Override
    // [GoodCode][OOP-23] instanceof 로 타입을 확인한 뒤 캐스트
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
