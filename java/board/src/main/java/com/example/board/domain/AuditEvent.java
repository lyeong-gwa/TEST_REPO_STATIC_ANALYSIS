package com.example.board.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 감사 로그 한 건. 관리자 조치와 로그인 실패 등을 기록한다.
 *
 * @param id         식별자 (저장 전 null)
 * @param actorId    행위자 회원 ID (비회원이면 null)
 * @param action     행위 코드
 * @param target     대상 (예: post:12)
 * @param clientIp   요청 IP
 * @param occurredAt 발생 시각
 */
public record AuditEvent(Long id, Long actorId, String action, String target, String clientIp,
                         LocalDateTime occurredAt) implements Serializable {

    public AuditEvent withId(Long newId) {
        return new AuditEvent(newId, actorId, action, target, clientIp, occurredAt);
    }
}
