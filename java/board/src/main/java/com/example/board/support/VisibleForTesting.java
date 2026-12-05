package com.example.board.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 테스트에서 쓰려고 접근 범위를 넓힌 멤버임을 표시한다 (Guava 의 @VisibleForTesting 과 같은 의미).
 * 운영 코드에서는 이 표시가 붙은 멤버를 호출하지 않는다.
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.CONSTRUCTOR, ElementType.TYPE})
public @interface VisibleForTesting {
}
