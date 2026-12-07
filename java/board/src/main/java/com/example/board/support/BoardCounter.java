package com.example.board.support;

/** 게시판 글 수 카운터. */
public class BoardCounter {

    private final Object lock = new Object();
    private int total;

    public void increase() {
        // [GoodCode][CON-12] 전용 잠금 객체 사용
        synchronized (lock) {
            total++;
        }
    }

    public int getTotal() {
        return total;
    }
}
