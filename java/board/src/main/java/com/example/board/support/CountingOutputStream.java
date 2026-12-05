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

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        out.write(b, off, len);
        count += len;
    }

    public long getCount() {
        return count;
    }

    /** close() 해도 원래 스트림은 닫지 않는 래퍼 (응답 스트림을 컨테이너가 닫도록 둘 때 쓴다). */
    // [GoodCode][OOP-07][BLK-15] 상위 클래스와 구별되는 이름 사용, 외부 제공용 API 이므로 public 으로 공개
    public static class NonClosingOutputStream extends FilterOutputStream {

        public NonClosingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void close() throws IOException {
            flush();
        }
    }
}
