package com.example.board.domain;

import java.util.Objects;

/**
 * 게시판 분류 (공지, 자유, 질문 ...).
 */
// [GoodCode][OOP-03] equals() 와 hashCode() 를 함께 재정의
public class Category {

    private Long id;
    private String code;
    private String name;
    private int sortOrder;
    private boolean writable;

    public Category() {
        this.writable = true;
    }

    public Category(Long id, String code, String name, int sortOrder) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.sortOrder = sortOrder;
        this.writable = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    /** 정렬용 키 (구 화면 호환). */
    public Short getSortKey() {
        // [GoodCode][NUM-04][NUM-05] Short.valueOf() 로 캐시된 래퍼 사용
        return Short.valueOf((short) sortOrder);
    }

    public boolean isWritable() {
        return writable;
    }

    public void setWritable(boolean writable) {
        this.writable = writable;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Category)) {
            return false;
        }
        Category other = (Category) o;
        // [GoodCode][TYP-01] 문자열 코드는 equals 로 비교
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
