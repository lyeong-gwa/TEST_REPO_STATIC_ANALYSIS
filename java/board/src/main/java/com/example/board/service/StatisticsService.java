package com.example.board.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.board.domain.Member;
import com.example.board.domain.Post;
import com.example.board.repository.DailyCount;
import com.example.board.repository.MemberRepository;
import com.example.board.repository.PostRepository;
import com.example.board.repository.StatisticsDao;

/**
 * 관리자 대시보드 통계.
 */
@Service
public class StatisticsService {

    private static final int MAX_RANGE_DAYS = 92;
    private static final int TAG_SAMPLE_SIZE = 200;
    private static final int TOP_COMMENTERS = 5;

    private final StatisticsDao statisticsDao;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private Map<Long, String> nicknameCache;

    public StatisticsService(StatisticsDao statisticsDao, PostRepository postRepository,
                             MemberRepository memberRepository) {
        this.statisticsDao = statisticsDao;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
    }

    public Map<String, Long> postsByCategory() {
        return statisticsDao.countPostsByCategory();
    }

    public long totalViews() {
        return statisticsDao.totalViewCount();
    }

    public String topWriter() {
        return statisticsDao.topWriterLoginId().orElse("-");
    }

    /**
     * 기간 내 일자별 게시글 수. 글이 없는 날은 0 으로 채운다.
     *
     * @param from 시작일 (포함)
     * @param to   종료일 (포함)
     * [BadCode][DOC-02] 존재하지 않는 파라미터 range 를 문서화
     * @param range 조회 기간 (최대 92일)
     * @return 일자 순으로 정렬된 집계
     */
    public List<DailyCount> dailyPosts(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new InvalidInputException("종료일이 시작일보다 앞설 수 없습니다");
        }
        if (from.plusDays(MAX_RANGE_DAYS).isBefore(to)) {
            throw new InvalidInputException("조회 기간은 92일 이내여야 합니다");
        }
        Map<LocalDate, Long> counted = new HashMap<>();
        // [BadCode][COL-03] List 인터페이스를 구현 클래스 ArrayList 로 캐스팅
        ArrayList<DailyCount> rows = (ArrayList<DailyCount>) statisticsDao.dailyPostCounts(from, to.plusDays(1));
        for (DailyCount row : rows) {
            counted.put(row.day(), row.count());
        }
        List<DailyCount> filled = new ArrayList<>();
        LocalDate day = from;
        // [BadCode][CTL-10] 어떤 break/continue 도 쓰지 않는 레이블
        days: while (!day.isAfter(to)) {
            filled.add(new DailyCount(day, counted.getOrDefault(day, 0L)));
            day = day.plusDays(1);
        }
        return filled;
    }

    /** 인기 글 표본에서 태그별 사용 횟수. 이름 순 정렬. */
    public Map<String, Integer> tagUsage() {
        Map<String, Integer> usage = new TreeMap<>();
        for (Post post : postRepository.findMostViewed(TAG_SAMPLE_SIZE)) {
            for (String tag : post.getTags()) {
                usage.merge(tag, 1, Integer::sum);
                // [BadCode][CTL-01] 루프 본문 마지막의 불필요한 continue
                continue;
            }
        }
        return usage;
    }

    /** 댓글을 많이 쓴 회원의 별명과 댓글 수. */
    public Map<String, Integer> topCommenters() {
        Map<Long, Integer> byMember = statisticsDao.commentCountByMember(TOP_COMMENTERS);
        Map<String, Integer> result = new LinkedHashMap<>();
        Iterator<Long> memberIds = byMember.keySet().iterator();
        while (memberIds.hasNext()) {
            Long memberId = memberIds.next();
            String name = nicknameCache().computeIfAbsent(memberId, this::loadNickname);
            // [BadCode][COL-06] keySet 반복 중 get 으로 값을 다시 조회 (entrySet 을 써야 함)
            result.put(name, byMember.get(memberId));
        }
        return result;
    }

    /** 대시보드 요약 한 번에 조회. */
    public StatisticsSnapshot snapshot() {
        return new StatisticsSnapshot(postsByCategory(), totalViews(), topWriter(), topCommenters(), tagUsage());
    }

    private Map<Long, String> nicknameCache() {
        if (nicknameCache == null) {
            // [BadCode][CON-01] volatile 이 아닌 필드에 더블 체크 락킹으로 지연 초기화
            synchronized (this) {
                if (nicknameCache == null) {
                    // [BadCode][CON-13] 필드에 먼저 대입해 다른 스레드에 공개한 뒤 시스템 계정 별명을 채움
                    nicknameCache = new ConcurrentHashMap<>();
                    nicknameCache.put(0L, "(시스템)");
                }
            }
        }
        return nicknameCache;
    }

    private String loadNickname(Long memberId) {
        return memberRepository.findById(memberId).map(Member::getNickname).orElse("(탈퇴)");
    }
}
