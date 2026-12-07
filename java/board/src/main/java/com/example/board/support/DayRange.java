package com.example.board.support;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 통계 화면에서 쓰는 날짜 범위(시작일~종료일, 양 끝 포함). for-each 로 하루씩 순회한다.
 */
// [BadCode][COL-10] Iterator 이면서 Iterable 을 구현하고 iterator() 에서 자기 자신을 돌려줌
public final class DayRange implements Iterator<LocalDate>, Iterable<LocalDate> {

    private final LocalDate end;
    private LocalDate next;

    public DayRange(LocalDate start, LocalDate end) {
        this.next = start;
        this.end = end;
    }

    @Override
    public boolean hasNext() {
        return !next.isAfter(end);
    }

    @Override
    public LocalDate next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        LocalDate current = next;
        next = next.plusDays(1);
        return current;
    }

    @Override
    public Iterator<LocalDate> iterator() {
        return this;
    }
}
