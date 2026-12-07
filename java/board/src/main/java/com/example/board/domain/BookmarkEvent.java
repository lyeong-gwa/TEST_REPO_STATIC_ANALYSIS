package com.example.board.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 북마크 등록/해제 이벤트. 감사 로그와 알림 전송에 쓴다.
 */
public record BookmarkEvent(Long memberId, Long postId, boolean added, LocalDateTime at) implements Serializable {

    // [GoodCode][OOP-13] record 는 구성요소로만 직렬화되므로 직렬화 훅(readObject)을 두지 않는다
    private static final long serialVersionUID = 1L;
}
