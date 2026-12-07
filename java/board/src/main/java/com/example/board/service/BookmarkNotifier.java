package com.example.board.service;

/**
 * 북마크가 등록되었을 때 외부 채널로 알리는 어댑터.
 */
public interface BookmarkNotifier {

    /**
     * 북마크 등록을 알린다.
     *
     * @param memberId 회원 ID
     * @param postId   게시글 ID
     * @return 알림에 성공하면 true
     */
    boolean notifyAdded(Long memberId, Long postId);

    /**
     * 채널 이름 (로그용).
     *
     * @return 채널 이름
     */
    String channel();
}
