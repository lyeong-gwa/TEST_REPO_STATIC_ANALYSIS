package com.example.board.service;

import com.example.board.support.SearchLimits;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** 사용자가 최근 검색한 키워드를 보관한다. */
// [GoodCode][OOP-01] 상수 클래스를 직접 참조
public class RecentSearchService {

    private final Deque<String> recent = new ArrayDeque<>();

    public void record(String keyword) {
        String trimmed = keyword.trim();
        if (trimmed.isEmpty() || trimmed.length() > SearchLimits.MAX_KEYWORD_LENGTH) {
            return;
        }
        recent.addFirst(trimmed);
        while (recent.size() > SearchLimits.MAX_RECENT) {
            recent.removeLast();
        }
    }

    public List<String> latest() {
        return List.copyOf(recent);
    }
}
