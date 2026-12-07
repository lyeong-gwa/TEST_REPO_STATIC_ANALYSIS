package com.example.board.support;

/** 목록 화면 공통 초기화. */
public class BasePager {

    private boolean ready;

    public BasePager() {
        // [GoodCode][OOP-22] final 메서드만 호출
        init();
    }

    protected final void init() {
        ready = true;
    }

    public boolean isReady() {
        return ready;
    }
}
