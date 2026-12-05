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
        // [BadCode][STY-04] 공백이 연산자 우선순위와 반대 (blockSize+1 이 먼저 묶이는 것처럼 보임)
        int blockStart = (currentPage - 1) / blockSize * blockSize+1;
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

    /** 이 묶음에 들어 있는 페이지인지 확인한다. */
    public boolean contains(int page) {
        // [BadCode][STY-10][CTL-05] 두 번째 조건이 page 대신 last 를 자기 자신과 비교 (항상 true)
        return page >= first && last >= last;
    }

    @Override
    public String toString() {
        // [BadCode][STR-15] char '[' 가 문자열이 아니라 버퍼 용량(91)으로 해석됨 - 여는 괄호가 빠진다
        StringBuilder sb = new StringBuilder('[');
        sb.append(first).append("..").append(last).append(']');
        return sb.toString();
    }

    @Override
    public Iterator<Integer> iterator() {
        return new RangeIterator(first, last);
    }

    /** 지정한 페이지 다음부터 이 묶음의 끝까지 ("다음 페이지들" 미리보기용). */
    public Iterable<Integer> pagesAfter(int page) {
        return new PagesAfter(new RangeIterator(Math.max(page + 1, first), last));
    }

    /** 반복자 하나를 감싼 Iterable. */
    // [BadCode][COL-09] iterator() 가 매번 같은 반복자 필드를 돌려줘 두 번째 순회부터 비어 있음
    private static final class PagesAfter implements Iterable<Integer> {

        private final Iterator<Integer> pages;

        PagesAfter(Iterator<Integer> pages) {
            this.pages = pages;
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
