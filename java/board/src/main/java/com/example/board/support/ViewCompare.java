package com.example.board.support;

/** 조회수 비교. */
public class ViewCompare {

    public boolean isSameCount(Integer postViews, Integer cachedViews) {
        // [GoodCode][TYP-01][TYP-08] equals 로 값 비교
        return postViews.equals(cachedViews);
    }
}
