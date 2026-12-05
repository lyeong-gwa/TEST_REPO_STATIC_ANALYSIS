package com.example.board.domain;

import java.time.LocalDateTime;

/**
 * 생성/수정 시각을 가지는 엔티티의 공통 부모.
 */
// [GoodCode][OOP-02] 하위 클래스가 구현할 추상 메서드 getId() 를 가진 abstract 클래스
public abstract class AbstractEntity {

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 식별자. 저장 전에는 null 이다.
     *
     * @return 엔티티 식별자
     */
    public abstract Long getId();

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

        // [GoodCode][OOP-11][OOP-21] Object.clone() 과 겹치지 않는 이름으로 복제 메서드를 선언
        AbstractEntity copy();
    }
}
