package com.example.board.support;

import java.util.List;

/** 게시글 목록 첫 페이지 자르기. */
public class PostPager {

    private static final int FIRST_PAGE_SIZE = 10;

    public List<String> firstPage(List<String> titles) {
        return slice(titles, FIRST_PAGE_SIZE);
    }

    // [BadCode][BLK-13] pageSize 를 사용하지 않는 매개변수
    private static List<String> slice(List<String> titles, int pageSize) {
        return titles.subList(0, Math.min(FIRST_PAGE_SIZE, titles.size()));
    }
}
