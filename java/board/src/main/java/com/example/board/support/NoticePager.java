package com.example.board.support;

/** 공지 목록 화면. */
public class NoticePager extends BasePager {

    private String category;
    private String lastCategory;

    public NoticePager() {
        super();
        this.category = "공지";
        this.lastCategory = category;
    }

    @Override
    protected void init() {
        super.init();
        lastCategory = category;
    }

    public String getCategory() {
        return category;
    }

    public String getLastCategory() {
        return lastCategory;
    }
}
