package com.example.board.service;

import java.io.IOException;
import java.io.ObjectOutputStream;

import com.example.board.domain.Post;

/**
 * 검색 결과 한 건.
 *
 * @param post      게시글
 * @param snippet   검색어가 강조된 요약
 * @param score     정렬 점수 (높을수록 앞)
 */
public record SearchHit(Post post, String snippet, int score) {

    // [BadCode][OOP-13] record 직렬화에서 무시되는 writeObject 선언
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
}
