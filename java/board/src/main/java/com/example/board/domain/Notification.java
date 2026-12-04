package com.example.board.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 회원에게 보내는 알림 메시지.
 *
 * @param recipientId 수신 회원 ID
 * @param type        알림 종류
 * @param message     본문
 * @param createdAt   생성 시각
 */
public record Notification(Long recipientId, NotificationType type, String message, LocalDateTime createdAt)
        implements Serializable {

    // [GoodCode][OOP-13] record 는 구성요소로만 직렬화되므로 serialPersistentFields 를 두지 않는다
    private static final long serialVersionUID = 1L;
}
