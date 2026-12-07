package com.example.board.support;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 통계 화면에서 쓰는 날짜 범위(시작일~종료일, 양 끝 포함). for-each 로 하루씩 순회한다.
 */
// [GoodCode][COL-10] 반복자는 Iterator 만 구현하고, 순회 가능한 쪽(DayRange) 이 호출마다 새 반복자를 만든다
public final class DayRange implements Iterable<LocalDate> {

    private final LocalDate start;
    private final LocalDate end;

    public DayRange(LocalDate start, LocalDate end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public Iterator<LocalDate> iterator() {
        return new DayIterator(start, end);
    }

    private static final class DayIterator implements Iterator<LocalDate> {

        private final LocalDate end;
        private LocalDate next;

        DayIterator(LocalDate start, LocalDate end) {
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
    }
}
