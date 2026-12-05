package com.example.board.service;

import com.example.board.domain.Notification;

/**
 * 발송기 공통 부모. 운영 로그에 쓸 표시 이름과 한 번에 보낼 최대 건수를 정한다.
 */
public abstract class AbstractNotificationSender implements NotificationSender {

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

    // [GoodCode][OOP-22] 생성자에서 부르지 않고, 객체가 다 만들어진 뒤 재정의된 channel() 로 만든다
    public String displayName() {
        return String.format("sender:%s", channel());
    }

    // [GoodCode][OOP-22] 하위 클래스 생성이 끝난 뒤에 재정의된 값을 읽는다
    public int batchLimit() {
        return maxBatchSize();
    }
}
