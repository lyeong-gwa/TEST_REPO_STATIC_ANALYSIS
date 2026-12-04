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
                return "게시글 숨김";
        }
        return "알림";
    }
}
