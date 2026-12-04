package com.example.board.support;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 기록한 바이트 수를 세는 출력 스트림. 리포트 다운로드 크기 로깅에 쓴다.
 */
// [GoodCode][RES-03] write(byte[],int,int) 도 재정의해 배열 단위로 한 번에 기록
public class CountingOutputStream extends FilterOutputStream {

    private long count;

    public CountingOutputStream(OutputStream out) {
        super(out);
    }

    @Override
    public void write(int b) throws IOException {
        out.write(b);
        count++;
    }

    public long getCount() {
        return count;
    }

    /** close() 해도 원래 스트림은 닫지 않는 래퍼 (응답 스트림을 컨테이너가 닫도록 둘 때 쓴다). */
    // [BadCode][OOP-07] 상위 클래스 java.io.FilterOutputStream 과 같은 이름의 중첩 클래스
    static class FilterOutputStream extends java.io.FilterOutputStream {

        FilterOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void close() throws IOException {
            flush();
        }
    }
}
