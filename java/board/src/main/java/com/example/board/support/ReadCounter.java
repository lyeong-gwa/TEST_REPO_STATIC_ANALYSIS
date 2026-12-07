package com.example.board.support;

/** 게시판 전체 조회수 누계. */
@ThreadSafe
public class ReadCounter {

    // [BadCode][CON-10] @ThreadSafe 클래스의 가변 필드가 패키지에 공개됨
    int totalViews;

    public synchronized void increase() {
        totalViews++;
    }

    public synchronized int get() {
        return totalViews;
    }
}
