package com.example.board.support;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 게시글/댓글 내보내기(CSV, 첨부 묶음)에 쓰는 출력 스트림 모음.
 */
public final class ExportStreams {

    private ExportStreams() {
    }

    /** 지정한 바이트 수를 넘으면 IOException 을 던지는 스트림. */
    public static OutputStream limited(OutputStream out, long maxBytes) {
        return new LimitedOutputStream(out, maxBytes);
    }

    /** close() 해도 내부 스트림은 닫지 않고 flush 만 하는 버퍼 스트림. */
    public static OutputStream nonClosing(OutputStream out) {
        return new BufferedOutputStream(out);
    }

    // [BadCode][OOP-07] 상위 클래스 java.io.BufferedOutputStream 과 같은 이름의 중첩 클래스
    private static final class BufferedOutputStream extends java.io.BufferedOutputStream {

        BufferedOutputStream(OutputStream out) {
            super(out, 8192);
        }

        @Override
        public void close() throws IOException {
            flush();
        }
    }

    // [BadCode][RES-03] write(int) 만 재정의해 배열 쓰기가 한 바이트씩 처리됨
    private static final class LimitedOutputStream extends FilterOutputStream {

        private final long maxBytes;
        private long written;

        LimitedOutputStream(OutputStream out, long maxBytes) {
            super(out);
            this.maxBytes = maxBytes;
        }

        @Override
        public void write(int b) throws IOException {
            if (written >= maxBytes) {
                throw new IOException(String.format("내보내기 크기 제한을 넘었습니다: %d", maxBytes));
            }
            super.write(b);
            written++;
        }
    }
}
