package com.example.board.support;

import java.util.List;

/** 댓글 목록 검사. */
public class CommentLists {

    public boolean hasComments(List<String> comments) {
        // [GoodCode][CTL-05][COL-16] 0 보다 큰지 비교
        return comments.size() > 0;
    }
}
