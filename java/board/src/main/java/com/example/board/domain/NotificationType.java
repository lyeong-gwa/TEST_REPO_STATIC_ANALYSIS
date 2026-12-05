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
        // [BadCode][CTL-03] default 가 없는 switch
        switch (this) {
            case COMMENT_ON_POST:
                return "새 댓글";
            case REPLY_ON_COMMENT:
                return "새 답글";
            case POST_HIDDEN:
            // [BadCode][CTL-11][CTL-10] case 가 빠진 WEEKLY_DIGEST: 는 레이블일 뿐이라 주간 요약은 기본 제목으로 떨어짐
            WEEKLY_DIGEST:
                return "운영 알림";
        }
        return "알림";
    }
}
