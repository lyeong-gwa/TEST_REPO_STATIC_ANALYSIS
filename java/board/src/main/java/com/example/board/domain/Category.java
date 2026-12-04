package com.example.board.domain;

/**
 * 게시판 분류 (공지, 자유, 질문 ...).
 */
// [BadCode][OOP-03] equals() 만 재정의하고 hashCode() 는 재정의하지 않음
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
        // [BadCode][NUM-04][NUM-05] new Short() 로 래퍼 객체 생성
        return new Short((short) sortOrder);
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
        // [BadCode][TYP-01] 문자열 코드를 == 로 비교
        return code == other.code;
    }
}
