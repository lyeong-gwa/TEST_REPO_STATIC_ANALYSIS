package com.example.board.legacy;

/**
 * 구 배포본(자바 8)에서 옮겨 온 첨부파일 체크섬 계산. 같은 값을 내야 해서 원본 그대로 release 8 로 컴파일한다.
 */
public final class LegacyChecksum {

    private static final int MODULUS = 65521;

    private LegacyChecksum() {
        throw new IllegalStateException("유틸리티 클래스는 생성할 수 없습니다");
    }

    /**
     * Adler-32 와 같은 방식의 체크섬.
     *
     * @param data 데이터
     * @return 체크섬
     */
    public static long adler(byte[] data) {
        long low = 1;
        long high = 0;
        for (byte b : data) {
            low = _(low + (b & 0xFF));
            high = _(high + low);
        }
        return (high << 16) | low;
    }

    // [BadCode][STY-16] 밑줄 한 글자 '_' 를 메서드 이름으로 사용 (자바 9 부터 키워드라 그 이상 버전으로는 컴파일되지 않음)
    private static long _(long value) {
        return value % MODULUS;
    }
}
