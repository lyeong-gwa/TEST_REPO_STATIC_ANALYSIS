package com.example.board.support;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 관리자 일괄 작업(통계 재집계, 첨부 정리 등)을 이름 붙인 스레드로 실행한다.
 */
public class TaskRunner {

    private static final AtomicInteger CREATED = new AtomicInteger();

    private final Object lock = new Object();
    private final String name;
    private int runs;

    // [GoodCode][BLK-06][BLK-05] 빈 static 블록과 빈 초기화 블록 제거
    public TaskRunner(String prefix) {