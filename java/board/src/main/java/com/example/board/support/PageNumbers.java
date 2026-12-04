package com.example.board.support;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 페이지 네비게이션에 표시할 번호 묶음 (예: 11 12 13 ... 20).
 * for-each 로 여러 번 순회할 수 있다.
 */
public final class PageNumbers implements Iterable<Integer> {

    private final int first;
    private final int last;

    public PageNumbers(int currentPage, int totalPages, int blockSize) {
        // [GoodCode][STY-04] 괄호와 일정한 공백으로 계산 순서를 드러냄
        int blockStart = ((currentPage - 1) / blockSize) * blockSize + 1;
        this.first = blockStart;
        this.last = Math.min(blockStart + blockSize - 1, Math.max(totalPages, 1));
    }

    public int getFirst() {
        return first;
    }

    public int getLast() {
        return last;
    }

    public boolean hasPreviousBlock() {
        return first > 1;
    }

    @Override
    public Iterator<Integer> iterator() {
        return new RangeIterator(first, last);
    }

    /** 지정한 페이지 다음부터 이 묶음의 끝까지 ("다음 페이지들" 미리보기용). */
    public Iterable<Integer> pagesAfter(int page) {
        return new PagesAfter(Math.max(page + 1, first), last);
    }

    /** 범위만 기억하고 순회할 때마다 새 반복자를 만드는 Iterable. */
    // [GoodCode][COL-09] iterator() 가 호출될 때마다 새 반복자를 만들어 여러 번 순회할 수 있음
    private static final class PagesAfter implements Iterable<Integer> {

        private final int start;
        private final int end;

        PagesAfter(int start, int end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public Iterator<Integer> iterator() {
            return pages;
        }
    }

    /** first..last 를 차례로 돌려주는 반복자. */
    // [BadCode][COL-10] Iterator 이면서 Iterable 을 구현하고 iterator() 에서 자기 자신을 돌려줌
    private static final class RangeIterator implements Iterator<Integer>, Iterable<Integer> {

        private final int end;
        private int next;

        RangeIterator(int start, int end) {
            this.next = start;
            this.end = end;
        }

        @Override
        public boolean hasNext() {
            return next <= end;
        }

        @Override
        public Integer next() {
            if (!hasNext()) {
                throw new NoSuchElementException("마지막 페이지 번호를 지났습니다");
            }
            int value = next;
            next++;
            return value;
        }

        @Override
        public Iterator<Integer> iterator() {
            return this;
        }
    }
}
