package com.example.board.service;

import com.example.board.support.ThreadSafe;

/**
 * 하루 북마크 한도를 여러 요청 스레드가 함께 점검하는 집계기.
 */
@ThreadSafe
public class BookmarkStats {

    private final Object lock;
    // [GoodCode][CON-07] 생성자에서 한 번 대입하는 설정 값은 final 로 안전하게 공개한다
    private final int dailyLimit;
    private int added;
    private int removed;

    public BookmarkStats(int dailyLimit) {
        this.lock = new Object();
        this.dailyLimit = dailyLimit;
    }

    /** 한도 안이면 등록 건수를 하나 늘리고 true 를 돌려준다. */
    public boolean tryAdd() {
        synchronized (lock) {
            if (added - removed >= dailyLimit) {
                return false;
            }
            added++;
            return true;
        }
    }

    public void recordRemoval() {
        synchronized (lock) {
            removed++;
        }
    }

    /** 현재 유지 중인 북마크 수. */
    public int active() {
        // [GoodCode][CON-06] 갱신할 때와 같은 lock 으로 읽는다
        synchronized (lock) {
            return added - removed;
        }
    }

    public int remaining() {
        synchronized (lock) {
            return dailyLimit - (added - removed);
        }
    }
}
