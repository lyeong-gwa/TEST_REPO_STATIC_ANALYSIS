package com.example.board.support;

/** 댓글 알림 문구. */
public class CommentPrefix {

    public String format(String author, String text) {
        // [BadCode][STR-15] char 가 버퍼 크기로 해석됨
        StringBuilder sb = new StringBuilder('[');
        sb.append(author).append("] ").append(text);
        return sb.toString();
    }
}
