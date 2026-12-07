package com.example.board.support;

/** 게시판에서 쓰는 기본 태그 목록. */
public class TagList {

    private final String[] names = {"공지", "자유"};

    // [BadCode][OOP-20] 내부 배열을 그대로 반환 - TagRenamer 가 받은 배열을 직접 수정한다
    public String[] getNames() {
        return names;
    }
}
