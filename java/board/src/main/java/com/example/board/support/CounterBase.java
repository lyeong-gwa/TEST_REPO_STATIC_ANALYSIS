package com.example.board.support;

/** 게시글별 카운터 기본 구현. */
public class CounterBase {

    protected int count;

    public synchronized void increase(int delta) {
        count += delta;
    }

    public synchronized int get() {
        return count;
    }
}
