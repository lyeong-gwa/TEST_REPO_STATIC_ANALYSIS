package com.example.board.web.dto;

import java.util.ArrayList;
import java.util.List;

import com.example.board.support.PageNumbers;
import com.example.board.support.PageQuery;

/**
 * 페이지 목록 응답.
 *
 * @param <T>         항목 타입
 * @param items       항목
 * @param page        현재 페이지
 * @param size        페이지 크기
 * @param totalCount  전체 건수
 * @param totalPages  전체 페이지 수
 * @param pageNumbers 네비게이션에 표시할 페이지 번호
 */
public record PageResponse<T>(List<T> items, int page, int size, long totalCount, int totalPages,
                              List<Integer> pageNumbers) {

    private static final int NAV_BLOCK = 10;

    public static <T> PageResponse<T> of(List<T> items, PageQuery query, long totalCount) {
        int totalPages = query.totalPages(totalCount);
        List<Integer> numbers = new ArrayList<>();
        for (Integer n : new PageNumbers(query.page(), totalPages, NAV_BLOCK)) {
            numbers.add(n);
        }
        return new PageResponse<>(items, query.page(), query.size(), totalCount, totalPages, numbers);
    }
}
