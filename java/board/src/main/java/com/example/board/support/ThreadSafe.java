package com.example.board.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 여러 스레드에서 동시에 사용해도 안전하도록 작성된 클래스임을 표시한다 (JCIP 의 @ThreadSafe 와 같은 의미).
 * 정적 분석 도구가 이 표시를 보고 동기화 누락을 검사한다.
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface ThreadSafe {
}
