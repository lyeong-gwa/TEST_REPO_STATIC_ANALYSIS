package com.example.board.support

/** 여러 스레드가 공유하는 클래스 표시. */
@Target(AnnotationTarget.CLASS)
annotation class ThreadSafe

/** 테스트에서만 호출하도록 열어 둔 멤버 표시. */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class VisibleForTesting
