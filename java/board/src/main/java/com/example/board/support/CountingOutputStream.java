package com.example.board.support;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 기록한 바이트 수를 세는 출력 스트림. 리포트 다운로드 크기 로깅에 쓴다.
 */
// [BadCode][RES-03] write(int) 만 재정의하고 write(byte[],int,int) 는 재정의하지 않음 - 배열 쓰기가 1바이트씩 처리된다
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
    // [BadCode][OOP-07][BLK-15] 상위 클래스 java.io.FilterOutputStream 과 같은 이름의 중첩 클래스 (패키지 전용인데 어디서도 쓰지 않음)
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
