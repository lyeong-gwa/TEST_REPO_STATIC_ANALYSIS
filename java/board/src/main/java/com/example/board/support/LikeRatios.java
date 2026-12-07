package com.example.board.support;

/** 게시글 추천 비율 표시 문구. */
public class LikeRatios {

    public String describe(int likes, int views) {
        double ratio = (double) likes / views;
        // [BadCode][TYP-05] NaN 과의 == 비교는 항상 false - 조회 0건일 때 "NaN" 이 그대로 출력됨
        if (ratio == Double.NaN) {
            return "집계 불가";
        }
        return "추천 비율 " + ratio;
    }
}
