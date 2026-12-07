package com.example.board.service;

import java.util.List;

/** 댓글에 달린 답글 수 집계. */
public class ReplyCounter {

    public int countReplies(List<String> replies) {
        // [GoodCode][BLK-11] 사용하지 않는 변수를 제거
        return replies.size();
    }
}
