package com.example.board.support;

/** 편집 중인 게시글 제목. */
public class PostTitleHolder {

    private String title = "";

    public synchronized void setTitle(String title) {
        this.title = title;
    }

    // [GoodCode][CON-14] getter 도 synchronized
    public synchronized String getTitle() {
        return title;
    }
}
