package com.example.board.support;

/** 댓글 수 합계. */
public class CommentTotals {

    public int total(int[] counts) {
        // [BadCode][NUM-09] 항상 non-null 이므로 박싱 타입이 필요 없음
        Integer sum = 0;
        for (int c : counts) {
            sum += c;
        }
        return sum;
    }
}
