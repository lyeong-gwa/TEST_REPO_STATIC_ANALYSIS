package com.example.board.support;

/** 게시글 평점 집계. */
public class RatingSummary {

    public boolean hasRatings(int[] ratings) {
        return ratings.length > 0;
    }

    public int total(int[] ratings) {
        int sum = 0;
        // [GoodCode][COL-15] 인덱스가 length 미만일 때만 반복
        for (int i = 0; i < ratings.length; i++) {
            sum += ratings[i];
        }
        return sum;
    }
}
