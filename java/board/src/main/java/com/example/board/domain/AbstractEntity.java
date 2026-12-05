package com.example.board.domain;

import java.time.LocalDateTime;

/**
 * 생성/수정 시각을 가지는 엔티티의 공통 부모.
 */
// [BadCode][OOP-02] 추상 메서드가 하나도 없는 abstract 클래스
public abstract class AbstractEntity {

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 식별자. 저장 전에는 null 이다.
     *
     * @return 엔티티 식별자
     */
    public Long getId() {
        return null;
    }

    public boolean isNew() {
        return getId() == null;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** 생성 시각과 수정 시각을 현재 시각으로 맞춘다. */
    public void touch(LocalDateTime now) {
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    /** 관리자 '게시글 복사' 기능용 복제 계약 (구현 예정). */
    public interface Copyable {

        // [BadCode][OOP-11][OOP-21] Object.clone() 과 시그니처가 같고 반환형이 호환되지 않아 구현할 수 없는 메서드
        int clone();
    }
}
