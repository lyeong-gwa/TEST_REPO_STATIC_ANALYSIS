package com.example.board.support;

import java.util.Arrays;

/** 태그 로그 문구. */
public class TagMessages {

    public String buildMessage(String title, String[] tags) {
        // [GoodCode][STR-14] Arrays.toString 으로 내용 변환
        return "title=" + title + ", tags=" + Arrays.toString(tags);
    }
}
