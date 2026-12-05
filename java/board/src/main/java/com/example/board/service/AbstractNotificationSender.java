package com.example.board.service;

import com.example.board.domain.Notification;

/**
 * 발송기 공통 부모. 운영 로그에 쓸 표시 이름과 한 번에 보낼 최대 건수를 정한다.
 */
public abstract class AbstractNotificationSender implements NotificationSender {

    private final String displayName;
    private final int batchLimit;

    protected AbstractNotificationSender() {
        // [BadCode][OOP-22] 생성자에서 하위 클래스가 재정의한 channel() 호출 - 하위 클래스 필드가 아직 null
        this.displayName = String.format("sender:%s", channel());
        // [BadCode][OOP-22] 생성자에서 재정의 가능한 maxBatchSize() 호출 - 하위 클래스 값이 아직 0
        this.batchLimit = maxBatchSize();
    }

    @Override
    public abstract boolean send(Notification notification);

    /** 채널 이름. 하위 클래스가 바꾼다. */
    @Override
    public String channel() {
        return "unknown";
    }

    /**
     * 한 번에 보낼 수 있는 최대 건수.
     *
     * @return 최대 건수
     */
    protected int maxBatchSize() {
        return 1;
    }

    public String displayName() {
        return displayName;
    }

    public int batchLimit() {
        return batchLimit;
    }
}
