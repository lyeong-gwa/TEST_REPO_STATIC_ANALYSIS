package com.example.board.support;

/** 게시글 추천 비율 표시 문구. */
public class LikeRatios {

    public String describe(int likes, int views) {
        double ratio = (double) likes / views;
        // [GoodCode][TYP-05] NaN 은 Double.isNaN 으로 검사
        if (Double.isNaN(ratio)) {
            return "집계 불가";
        }
        return "추천 비율 " + ratio;
    }
}
