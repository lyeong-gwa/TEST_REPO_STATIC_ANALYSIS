package com.example.board.service;

import java.util.HashSet;
import java.util.Set;

/** 게시글 태그 중복 제거. */
public class TagSetService {

    // [GoodCode][OOP-03] equals() 와 같은 필드로 hashCode() 도 재정의
    static class Tag {
        private final String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Tag && ((Tag) o).name.equals(name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    public int countUnique(String[] names) {
        // [GoodCode][OOP-19] hashCode() 가 있는 Tag 를 해시 컬렉션에 저장
        Set<Tag> tags = new HashSet<>();
        for (String name : names) {
            tags.add(new Tag(name));
        }
        return tags.size();
    }
}
