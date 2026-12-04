package com.example.board.domain;

import java.io.ObjectStreamField;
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

    private static final long serialVersionUID = 1L;

    // [BadCode][OOP-13] record 직렬화에서 무시되는 serialPersistentFields 선언
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("recipientId", Long.class),
            new ObjectStreamField("message", String.class)
    };
}
