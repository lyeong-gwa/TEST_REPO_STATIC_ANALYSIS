package com.example.board.repository;

import java.time.LocalDate;

/**
 * 일자별 건수 집계 행.
 *
 * @param day   집계 일자
 * @param count 건수
 */
public record DailyCount(LocalDate day, long count) {
}
