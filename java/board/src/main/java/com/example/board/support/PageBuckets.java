package com.example.board.support;

/** 게시글을 캐시 구간으로 나눈다. */
public class PageBuckets {

    public int bucketOf(Long postId) {
        // [GoodCode][STY-15] 의도한 구간 수로 나눈 나머지 사용
        return postId.intValue() % 10;
    }
}
