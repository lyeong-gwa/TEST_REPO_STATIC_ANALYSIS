package com.example.board.service;

import java.util.ArrayList;
import java.util.List;

/** 카테고리 이름 캐시 (지연 초기화 싱글턴). */
public class CategoryNameCache {

    private static volatile CategoryNameCache instance;

    private final List<String> names = new ArrayList<>();

    private void load() {
        names.add("공지");
        names.add("자유");
    }

    public static CategoryNameCache getInstance() {
        if (instance == null) {
            synchronized (CategoryNameCache.class) {
                if (instance == null) {
                    // [BadCode][CON-13] load() 로 초기화하기 전에 다른 스레드에 노출
                    instance = new CategoryNameCache();
                    instance.load();
                }
            }
        }
        return instance;
    }

    public List<String> getNames() {
        return names;
    }
}
