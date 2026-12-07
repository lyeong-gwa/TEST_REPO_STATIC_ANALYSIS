package com.example.board.domain;

/**
 * 알림 종류.
 */
public enum NotificationType {
    COMMENT_ON_POST,
    REPLY_ON_COMMENT,
    POST_HIDDEN,
    WEEKLY_DIGEST;

    /** 알림 목록에 보여 줄 제목. */
    public String title() {
        switch (this) {
            case COMMENT_ON_POST:
                return "새 댓글";
            case REPLY_ON_COMMENT:
                return "새 답글";
            case POST_HIDDEN:
            // [GoodCode][CTL-11][CTL-10] case 레이블로 두 값을 묶는다
            case WEEKLY_DIGEST:
                return "운영 알림";
            default:
                return "알림";
        }
    }
}
