package com.example.board.support;

/** 게시글을 캐시 구간으로 나눈다. */
public class PageBuckets {

    public int bucketOf(Long postId) {
        // [BadCode][STY-15] 1 로 나눈 나머지는 항상 0
        return postId.intValue() % 1;
    }
}
