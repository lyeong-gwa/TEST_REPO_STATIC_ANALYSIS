package com.example.board.service;

import java.util.List;

/** 댓글에 달린 답글 수 집계. */
public class ReplyCounter {

    public int countReplies(List<String> replies) {
        // [BadCode][BLK-11] 읽지 않는 지역 변수
        int unused = replies.size() * 2;
        return replies.size();
    }
}
