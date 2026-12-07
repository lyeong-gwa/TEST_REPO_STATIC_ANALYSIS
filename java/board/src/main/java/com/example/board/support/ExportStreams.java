package com.example.board.support;

import java.io.BufferedOutputStream;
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
        return new NonClosingOutputStream(out);
    }

    // [GoodCode][OOP-07] 상위 클래스(BufferedOutputStream)와 다른 이름을 쓴다
    private static final class NonClosingOutputStream extends BufferedOutputStream {

        NonClosingOutputStream(OutputStream out) {
            super(out, 8192);
        }

        @Override
        public void close() throws IOException {
            flush();
        }
    }

    // [GoodCode][RES-03] write(byte[], int, int) 도 재정의해 배열 단위로 쓴다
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

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (written + len > maxBytes) {
                throw new IOException(String.format("내보내기 크기 제한을 넘었습니다: %d", maxBytes));
            }
            out.write(b, off, len);
            written += len;
        }
    }
}
