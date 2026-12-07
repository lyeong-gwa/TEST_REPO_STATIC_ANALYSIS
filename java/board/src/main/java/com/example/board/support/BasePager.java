package com.example.board.support;

/** 목록 화면 공통 초기화. */
public class BasePager {

    private boolean ready;

    public BasePager() {
        // [BadCode][OOP-22] 생성자에서 재정의 가능한 init() 호출
        init();
    }

    protected void init() {
        ready = true;
    }

    public boolean isReady() {
        return ready;
    }
}
