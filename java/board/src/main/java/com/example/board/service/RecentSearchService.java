package com.example.board.service;

import com.example.board.support.SearchLimits;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** 사용자가 최근 검색한 키워드를 보관한다. */
// [BadCode][OOP-01] 상수를 쓰려고 SearchLimits 인터페이스를 구현
public class RecentSearchService implements SearchLimits {

    private final Deque<String> recent = new ArrayDeque<>();

    public void record(String keyword) {
        String trimmed = keyword.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_KEYWORD_LENGTH) {
            return;
        }
        recent.addFirst(trimmed);
        while (recent.size() > MAX_RECENT) {
            recent.removeLast();
        }
    }

    public List<String> latest() {
        return List.copyOf(recent);
    }
}
