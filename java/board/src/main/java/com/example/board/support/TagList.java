package com.example.board.support;

/** 게시판에서 쓰는 기본 태그 목록. */
public class TagList {

    private final String[] names = {"공지", "자유"};

    // [GoodCode][OOP-20] 복사본을 반환
    public String[] getNames() {
        return names.clone();
    }
}
