package com.example.board.service;

import java.util.HashSet;
import java.util.Set;

/** 게시글 태그 중복 제거. */
public class TagSetService {

    // [BadCode][OOP-03] equals() 만 재정의하고 hashCode() 는 재정의하지 않음
    static class Tag {
        private final String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Tag && ((Tag) o).name.equals(name);
        }
    }

    public int countUnique(String[] names) {
        // [BadCode][OOP-19] hashCode() 없는 Tag 를 해시 컬렉션에 저장
        Set<Tag> tags = new HashSet<>();
        for (String name : names) {
            tags.add(new Tag(name));
        }
        return tags.size();
    }
}
