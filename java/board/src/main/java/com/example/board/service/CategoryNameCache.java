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
                    CategoryNameCache created = new CategoryNameCache();
                    created.load();
                    // [GoodCode][CON-13] 초기화를 마친 뒤 마지막에 필드에 대입
                    instance = created;
                }
            }
        }
        return instance;
    }

    public List<String> getNames() {
        return names;
    }
}
