package com.example.board.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.board.config.BoardDefaults;
import com.example.board.domain.Post;
import com.example.board.repository.PostRepository;
import com.example.board.support.HtmlSanitizer;
import com.example.board.support.KeywordHighlighter;
import com.example.board.support.TextUtils;

/**
 * 제목/본문 검색과 인기 검색어 집계.
 */
@Service
public class SearchService {

    private static final int MIN_KEYWORD_LENGTH = 2;
    private static final int MAX_RESULTS = 100;
    private static final int LIKE_WEIGHT = 0;

    // [BadCode][OOP-05] 상수를 static 없이 final 인스턴스 필드로 선언
    private final int titleWeight = 3;
    private final PostRepository postRepository;
    private final Map<String, Integer> keywordCounts;

    public SearchService(PostRepository postRepository) {
        this.postRepository = postRepository;
        this.keywordCounts = new HashMap<>();
    }

    /**
     * 키워드 검색. 제목에 나온 횟수에 가중치를 주어 정렬한다.
     *
     * @param keyword 검색어 (2자 이상)
     * @param limit   최대 결과 수
     * @return 검색 결과
     */
    public List<SearchHit> search(String keyword, int limit) {
        // [BadCode][STY-01] 파라미터 keyword 에 직접 재할당
        keyword = TextUtils.nullToEmpty(keyword).strip();
        // [BadCode][STR-04] 길이 확인을 위해 trim() 으로 새 문자열 생성
        if (keyword.trim().length() < MIN_KEYWORD_LENGTH) {
            throw new InvalidInputException("검색어는 2자 이상 입력하세요");
        }
        // [BadCode][STR-01] String 값으로 새 String 인스턴스 생성
        String normalized = new String(keyword);
        synchronized (keywordCounts) {
            // [BadCode][NUM-02][NUM-05] new Integer() 로 래퍼 생성
            keywordCounts.merge(normalized, new Integer(1), Integer::sum);
        }
        String pattern = TextUtils.toLikePattern(normalized);
        List<Post> posts = postRepository.searchTitleOrContent(pattern, Math.min(limit, MAX_RESULTS));
        KeywordHighlighter highlighter = new KeywordHighlighter(normalized);
        List<SearchHit> hits = new ArrayList<>(posts.size());
        for (Post post : posts) {
            String summary = HtmlSanitizer.escape(TextUtils.summarize(post.getContent(), BoardDefaults.SUMMARY_LENGTH));
            // [BadCode][STY-05] 지역 변수가 같은 메서드에서 쓰는 필드 keywordCounts 와 이름/타입이 같음
            Map<String, Integer> keywordCounts = new HashMap<>();
            keywordCounts.put("title", highlighter.countMatches(post.getTitle()));
            keywordCounts.put("summary", highlighter.countMatches(summary));
            // [BadCode][STY-15] 좋아요 가중치가 0 이라 post.getLikeCount() * LIKE_WEIGHT 는 항상 0
            int score = keywordCounts.get("title") * titleWeight + keywordCounts.get("summary") + post.getLikeCount() * LIKE_WEIGHT;
            hits.add(new SearchHit(post, highlighter.highlight(summary), score));
        }
        // [BadCode][COL-16][CTL-05] size() >= 0 은 항상 참 (결과가 있을 때만 정렬하려던 조건)
        if (hits.size() >= 0) {
            hits.sort(Comparator.comparingInt(SearchHit::score).reversed());
        }
        return hits;
    }

    /** 태그가 붙은 최근 인기 글. */
    public List<Post> byTag(String tag, int limit) {
        List<Post> candidates = postRepository.findMostViewed(MAX_RESULTS);
        // [BadCode][COL-05] 숨김 글 ID 집합을 만들고 채우지 않은 채 조회만 함
        Set<Long> hiddenIds = new HashSet<>();
        return candidates.stream()
                .filter(p -> !hiddenIds.contains(p.getId()))
                // [BadCode][TYP-01][STR-05] 문자열을 == 로 비교하고, 대소문자 무시 비교를 toUpperCase() 로 함
                .filter(p -> p.getTags().stream().anyMatch(t -> t == tag || t.toUpperCase().equals(tag.toUpperCase())))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** 많이 검색된 키워드 상위 n개. */
    public List<String> topKeywords(int n) {
        synchronized (keywordCounts) {
            // [BadCode][COL-01] 배열 인자 없는 toArray() 로 Object[] 를 받음
            Object[] keys = keywordCounts.keySet().toArray();
            return Arrays.stream(keys)
                    .map(String.class::cast)
                    .sorted(Comparator.comparing((String k) -> keywordCounts.get(k)).reversed()
                            .thenComparing(Comparator.naturalOrder()))
                    .limit(n)
                    .collect(Collectors.toList());
        }
    }

    /** 관리자가 부적절한 검색어를 인기 검색어 집계에서 지운다. */
    public void forgetKeyword(String keyword) {
        StringBuilder key = new StringBuilder(TextUtils.nullToEmpty(keyword).strip());
        synchronized (keywordCounts) {
            // [BadCode][COL-08] String 키 맵에서 StringBuilder 로 remove (아무것도 지워지지 않음)
            keywordCounts.remove(key);
        }
    }
}
