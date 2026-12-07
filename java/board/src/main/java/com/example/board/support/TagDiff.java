package com.example.board.support;

/** 게시글 태그와 임시저장 태그 비교. */
public class TagDiff {

    public boolean sameTags(String[] postTags, String[] draftTags) {
        // [BadCode][COL-14] 배열의 equals 는 내용이 아닌 참조만 비교
        return postTags.equals(draftTags);
    }
}
