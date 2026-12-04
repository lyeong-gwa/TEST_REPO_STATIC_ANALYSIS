package com.example.board.service;

import com.example.board.domain.Notification;

/**
 * 알림을 외부 채널(메일, 푸시 ...)로 보내는 어댑터.
 */
public interface NotificationSender {

    /**
     * 알림 한 건을 보낸다.
     *
     * @param notification 보낼 알림
     * @return 전송에 성공하면 true
     */
    boolean send(Notification notification);

    /**
     * 채널 이름 (로그용).
     *
     * @return 채널 이름
     */
    String channel();
}
