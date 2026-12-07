package com.example.board.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 개발/데모 환경용 알림기. 실제로 보내지 않고 로그만 남긴다.
 */
@Component
public class LogBookmarkNotifier implements BookmarkNotifier {

    private static final Logger log = LoggerFactory.getLogger(LogBookmarkNotifier.class);

    @Override
    public boolean notifyAdded(Long memberId, Long postId) {
        log.debug("북마크 알림: 회원 {}, 게시글 {}", memberId, postId);
        return true;
    }

    @Override
    public String channel() {
        return "log";
    }
}
