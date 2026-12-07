package com.example.board.support;

/** 게시글 평점 집계. */
public class RatingSummary {

    public boolean hasRatings(int[] ratings) {
        return ratings.length > 0;
    }

    public int total(int[] ratings) {
        int sum = 0;
        for (int i = 0; i <= ratings.length; i++) {
            // [BadCode][COL-15] i 가 ratings.length 와 같아질 수 있음
            sum += ratings[i];
        }
        return sum;
    }
}
