package com.example.board.support;

import java.util.List;

/** 댓글 목록 검사. */
public class CommentLists {

    public boolean hasComments(List<String> comments) {
        // [BadCode][CTL-05][COL-16] size() 는 항상 0 이상이라 항상 true
        return comments.size() >= 0;
    }
}
