package com.example.board.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PagingTest {

    @Test
    void parsesValidParameters() {
        PageQuery query = PageQuery.parse("3", "15", 20, 100);

        assertThat(query.page()).isEqualTo(3);
        assertThat(query.size()).isEqualTo(15);
        assertThat(query.offset()).isEqualTo(30);
    }

    @Test
    void fallsBackOnInvalidParameters() {
        PageQuery query = PageQuery.parse("abc", "-5", 20, 100);

        assertThat(query.page()).isEqualTo(1);
        assertThat(query.size()).isEqualTo(20);
    }

    @Test
    void capsPageSize() {
        assertThat(PageQuery.parse("1", "1000", 20, 100).size()).isEqualTo(100);
    }

    @Test
    void rejectsZeroPage() {
        assertThatThrownBy(() -> new PageQuery(0, 10)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void computesTotalPages() {
        PageQuery query = new PageQuery(1, 10);

        assertThat(query.totalPages(0)).isEqualTo(1);
        assertThat(query.totalPages(10)).isEqualTo(1);
        assertThat(query.totalPages(11)).isEqualTo(2);
    }

    @Test
    void pageNumbersCanBeIteratedTwice() {
        PageNumbers numbers = new PageNumbers(12, 25, 10);
        List<Integer> first = new ArrayList<>();
        List<Integer> second = new ArrayList<>();
        numbers.forEach(first::add);
        numbers.forEach(second::add);

        assertThat(first).containsExactly(11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
        assertThat(second).isEqualTo(first);
        assertThat(numbers.hasPreviousBlock()).isTrue();
    }

    @Test
    void lastBlockStopsAtTotalPages() {
        PageNumbers numbers = new PageNumbers(23, 25, 10);

        assertThat(numbers.getFirst()).isEqualTo(21);
        assertThat(numbers.getLast()).isEqualTo(25);
    }
}
