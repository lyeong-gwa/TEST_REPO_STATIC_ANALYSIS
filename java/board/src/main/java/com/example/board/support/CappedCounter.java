package com.example.board.support;

/** 양수만 더하는 카운터. */
public class CappedCounter extends CounterBase {

    @Override
    // [BadCode][CON-11] 상위 synchronized 메서드를 동기화 없이 재정의 (선언은 위 애너테이션부터)
    public void increase(int delta) {
        if (delta > 0) {
            count += delta;
        }
    }
}
