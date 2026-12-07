package com.example.board.support;

/** 기본 태그의 첫 항목 이름을 바꾼다. */
public class TagRenamer {

    public void renameFirst(TagList list, String newName) {
        String[] names = list.getNames();
        names[0] = newName;
    }
}
