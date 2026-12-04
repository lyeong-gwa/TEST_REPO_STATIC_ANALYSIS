package com.example.board.web;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.service.SearchHit;
import com.example.board.service.SearchService;
import com.example.board.web.dto.PostSummaryResponse;

/**
 * 검색 API.
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;
    private final Clock clock;

    public SearchController(SearchService searchService, Clock clock) {
        this.searchService = searchService;
        this.clock = clock;
    }

    @GetMapping
    public List<SearchHit> search(@RequestParam("q") String keyword,
                                  @RequestParam(defaultValue = "20") int limit) {
        return searchService.search(keyword, limit);
    }

    @GetMapping("/tags/{tag}")
    public List<PostSummaryResponse> byTag(@PathVariable String tag, @RequestParam(defaultValue = "20") int limit) {
        LocalDateTime now = LocalDateTime.now(clock);
        return searchService.byTag(tag, limit).stream()
                .map(p -> PostSummaryResponse.of(p, now))
                .collect(Collectors.toList());
    }

    @GetMapping("/keywords/top")
    public List<String> topKeywords(@RequestParam(defaultValue = "10") int n) {
        return searchService.topKeywords(n);
    }
}
