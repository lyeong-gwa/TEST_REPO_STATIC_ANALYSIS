package com.example.board.domain;

import java.util.Objects;

/**
 * 게시글 첨부파일 메타데이터. 실제 파일은 업로드 디렉터리에 storedName 으로 저장된다.
 */
// [GoodCode][OOP-03] equals() 와 hashCode() 를 함께 재정의
public class Attachment extends AbstractEntity {

    private Long id;
    private Long postId;
    private String originalName;
    private String storedName;
    private long size;
    private String contentType;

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

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getStoredName() {
        return storedName;
    }

    public void setStoredName(String storedName) {
        this.storedName = storedName;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Attachment)) {
            return false;
        }
        Attachment other = (Attachment) o;
        return Objects.equals(storedName, other.storedName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(storedName);
    }
}
