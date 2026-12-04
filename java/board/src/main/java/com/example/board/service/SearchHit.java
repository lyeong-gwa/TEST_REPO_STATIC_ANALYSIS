package com.example.board.service;

import com.example.board.domain.Post;

/**
 * 검색 결과 한 건.
 *
 * @param post      게시글
 * @param snippet   검색어가 강조된 요약
 * @param score     정렬 점수 (높을수록 앞)
 */
// [GoodCode][OOP-13] record 에는 직렬화 훅(writeObject 등) 을 두지 않는다
public record SearchHit(Post post, String snippet, int score) {
}
