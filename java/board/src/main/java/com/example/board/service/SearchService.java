package com.example.board.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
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

    // [GoodCode][OOP-05] 상수는 static final 로 선언
    private static final int TITLE_WEIGHT = 3;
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
        // [GoodCode][STY-01] 파라미터는 그대로 두고 정규화한 값은 지역 변수에 담는다
        String normalized = TextUtils.nullToEmpty(keyword).strip();
        // [GoodCode][STR-04] 이미 정리한 문자열의 길이를 바로 확인 (trim() 으로 새 문자열을 만들지 않음)
        if (normalized.length() < MIN_KEYWORD_LENGTH) {
            throw new InvalidInputException("검색어는 2자 이상 입력하세요");
        }
        // [GoodCode][STR-01] 문자열을 새 인스턴스로 복사하지 않고 그대로 사용
        String pattern = TextUtils.toLikePattern(normalized);
        synchronized (keywordCounts) {
            // [GoodCode][NUM-02][NUM-05] 오토박싱(Integer.valueOf) 으로 캐시된 값 사용
            keywordCounts.merge(normalized, 1, Integer::sum);
        }
        List<Post> posts = postRepository.searchTitleOrContent(pattern, Math.min(limit, MAX_RESULTS));
        KeywordHighlighter highlighter = new KeywordHighlighter(normalized);
        List<SearchHit> hits = new ArrayList<>(posts.size());
        for (Post post : posts) {
            String summary = HtmlSanitizer.escape(TextUtils.summarize(post.getContent(), BoardDefaults.SUMMARY_LENGTH));
            // [GoodCode][STY-05] 필드와 겹치지 않는 지역 변수 이름 사용
            Map<String, Integer> matchCounts = new HashMap<>();
            matchCounts.put("title", highlighter.countMatches(post.getTitle()));
            matchCounts.put("summary", highlighter.countMatches(summary));
            int score = matchCounts.get("title") * TITLE_WEIGHT + matchCounts.get("summary");
            hits.add(new SearchHit(post, highlighter.highlight(summary), score));
        }
        hits.sort(Comparator.comparingInt(SearchHit::score).reversed());
        return hits;
    }

    /** 태그가 붙은 최근 인기 글. */
    public List<Post> byTag(String tag, int limit) {
        List<Post> candidates = postRepository.findMostViewed(MAX_RESULTS);
        // [GoodCode][COL-05] 숨김 글 ID 집합을 실제로 채운 뒤 조회에 사용
        Set<Long> hiddenIds = candidates.stream().filter(p -> !p.getStatus().isVisible()).map(Post::getId)
                .collect(Collectors.toSet());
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
