package com.example.board.domain;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 북마크 등록/해제 이벤트. 감사 로그와 알림 전송에 쓴다.
 */
public record BookmarkEvent(Long memberId, Long postId, boolean added, LocalDateTime at) implements Serializable {

    private static final long serialVersionUID = 1L;

    // [BadCode][OOP-13] record 직렬화에서 무시되는 readObject 선언
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
    }
}
