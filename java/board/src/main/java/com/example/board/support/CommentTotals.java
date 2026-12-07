package com.example.board.support;

/** 댓글 수 합계. */
public class CommentTotals {

    public int total(int[] counts) {
        // [GoodCode][NUM-09] 기본 타입 사용
        int sum = 0;
        for (int c : counts) {
            sum += c;
        }
        return sum;
    }
}
