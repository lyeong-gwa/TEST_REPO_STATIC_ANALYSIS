package com.example.board.support;

/** 댓글 알림 문구. */
public class CommentPrefix {

    public String format(String author, String text) {
        // [GoodCode][STR-15] 문자열로 초기화
        StringBuilder sb = new StringBuilder("[");
        sb.append(author).append("] ").append(text);
        return sb.toString();
    }
}
