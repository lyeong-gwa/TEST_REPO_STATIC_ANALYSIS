package com.example.board.support;

import java.util.Arrays;

/** 게시글 태그와 임시저장 태그 비교. */
public class TagDiff {

    public boolean sameTags(String[] postTags, String[] draftTags) {
        // [GoodCode][COL-14] Arrays.equals 로 내용 비교
        return Arrays.equals(postTags, draftTags);
    }
}
