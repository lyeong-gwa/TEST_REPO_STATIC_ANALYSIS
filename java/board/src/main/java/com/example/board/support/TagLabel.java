package com.example.board.support;

/** 화면에 보여 줄 태그 이름. */
public class TagLabel {

    private final String name;

    public TagLabel(String name) {
        this.name = name;
    }

    // [BadCode][OOP-21] @Override 누락
    public String toString() {
        return "Tag:" + name;
    }
}
