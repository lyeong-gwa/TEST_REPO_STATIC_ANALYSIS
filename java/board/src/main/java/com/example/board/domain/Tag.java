package com.example.board.domain;

import java.util.Objects;

/**
 * 게시글에 붙는 태그. 이름이 같으면 같은 태그다.
 */
// [BadCode][OOP-03] equals() 만 재정의하고 hashCode() 는 재정의하지 않음
public class Tag {

    private final String name;

    public Tag(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return Objects.equals(name, ((Tag) other).name);
    }
}
