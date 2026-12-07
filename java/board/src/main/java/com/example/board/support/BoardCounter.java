package com.example.board.support;

/** 게시판 글 수 카운터. */
public class BoardCounter {

    private final String lockName = "board";
    private int total;

    public void increase() {
        // [BadCode][CON-12] String 객체로 동기화
        synchronized (lockName) {
            total++;
        }
    }

    public int getTotal() {
        return total;
    }
}
