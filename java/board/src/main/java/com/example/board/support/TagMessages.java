package com.example.board.support;

/** 태그 로그 문구. */
public class TagMessages {

    public String buildMessage(String title, String[] tags) {
        // [BadCode][STR-14] 배열을 문자열로 암시적 변환
        return "title=" + title + ", tags=" + tags;
    }
}
