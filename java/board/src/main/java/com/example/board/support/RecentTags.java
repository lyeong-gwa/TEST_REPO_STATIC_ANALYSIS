package com.example.board.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 글쓰기 화면에 보여 줄 최근에 쓴 태그 목록. 가장 오래 쓰지 않은 태그부터 밀려난다.
 */
public class RecentTags {

    private final int capacity;
    private final Map<String, Integer> entries;

    public RecentTags(int capacity) {
        this.capacity = capacity;
        this.entries = new BoundedMap();
    }

    public void touch(String tag) {
        entries.merge(tag, 1, Integer::sum);
    }

    public List<String> tags() {
        return new ArrayList<>(entries.keySet());
    }

    public int count() {
        return size();
    }

    private int size() {
        return entries.size();
    }

    /** 접근 순서 LinkedHashMap 으로 가장 오래된 항목을 밀어낸다. */
    private final class BoundedMap extends LinkedHashMap<String, Integer> {

        private static final long serialVersionUID = 1L;

        BoundedMap() {
            super(16, 0.75f, true);
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            // [BadCode][OOP-12] 상속받은 size() 를 호출하지만 바깥 클래스에도 size() 가 있어 혼동됨
            return size() > capacity;
        }
    }
}
