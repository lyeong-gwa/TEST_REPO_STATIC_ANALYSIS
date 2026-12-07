package com.example.board.support;

/** 화면에 보여 줄 태그 이름. */
public class TagLabel {

    private final String name;

    public TagLabel(String name) {
        this.name = name;
    }

    // [GoodCode][OOP-21] @Override 추가
    @Override
    public String toString() {
        return "Tag:" + name;
    }
}
