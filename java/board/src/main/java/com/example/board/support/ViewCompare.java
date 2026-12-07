package com.example.board.support;

/** 조회수 비교. */
public class ViewCompare {

    public boolean isSameCount(Integer postViews, Integer cachedViews) {
        // [BadCode][TYP-01][TYP-08] Integer 참조 비교
        return postViews == cachedViews;
    }
}
