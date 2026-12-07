package com.example.board.support;

/** 양수만 더하는 카운터. */
public class CappedCounter extends CounterBase {

    @Override
    // [GoodCode][CON-11] synchronized 유지
    public synchronized void increase(int delta) {
        if (delta > 0) {
            count += delta;
        }
    }
}
