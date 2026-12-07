package com.example.board.support;

/** 편집 중인 게시글 제목. */
public class PostTitleHolder {

    private String title = "";

    public synchronized void setTitle(String title) {
        this.title = title;
    }

    // [BadCode][CON-14] setter 는 synchronized 인데 getter 는 동기화 없이 읽음
    public String getTitle() {
        return title;
    }
}
