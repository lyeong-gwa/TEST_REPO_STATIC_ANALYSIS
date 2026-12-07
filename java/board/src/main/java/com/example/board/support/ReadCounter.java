package com.example.board.support;

/** 게시판 전체 조회수 누계. */
@ThreadSafe
public class ReadCounter {

    // [GoodCode][CON-10] private 으로 감추고 동기화된 메서드로만 접근
    private int totalViews;

    public synchronized void increase() {
        totalViews++;
    }

    public synchronized int get() {
        return totalViews;
    }
}
