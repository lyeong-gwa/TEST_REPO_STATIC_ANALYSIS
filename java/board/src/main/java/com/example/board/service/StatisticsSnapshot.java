package com.example.board.service;

import java.util.Map;

/**
 * 대시보드 통계 요약.
 *
 * @param postsByCategory 분류별 게시글 수
 * @param totalViews      전체 조회수
 * @param topWriter       최다 작성자 로그인 ID
 * @param topCommenters   댓글 상위 회원
 * @param tagUsage        태그 사용 횟수
 */
public record StatisticsSnapshot(Map<String, Long> postsByCategory, long totalViews, String topWriter,
                                 Map<String, Integer> topCommenters, Map<String, Integer> tagUsage) {
}
