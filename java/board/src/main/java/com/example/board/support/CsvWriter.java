package com.example.board.support;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 간단한 CSV 작성기 (RFC 4180 따옴표 규칙).
 */
public class CsvWriter {

    private static final char SEPARATOR = ',';
    private static final char QUOTE = '"';
    private static final String LINE_END = "\r\n";
    private static final int FLUSH_CHUNK = 500;

    private final Writer writer;
    // [GoodCode][OOP-06] 필드는 메서드보다 앞에 선언
    private int rows;

    public CsvWriter(Writer writer) {
        // [GoodCode][OOP-04] 생성자는 인스턴스 필드만 초기화 (정적 카운터 없음)
        this.writer = writer;
    }

    // [GoodCode][CON-04] 메서드 레벨 synchronized 없이 작성 (요청 스레드 하나가 전용으로 사용)
    public void writeRow(List<String> cells) throws IOException {
        StringBuilder line = new StringBuilder();
        // [GoodCode][CTL-10] 쓰지 않는 레이블을 달지 않은 루프
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                line.append(SEPARATOR);
            }
            // [GoodCode][STR-02] 문자열 누적은 StringBuilder.append 로
            line.append(escape(cells.get(i)));
        }
        line.append(LINE_END);
        writer.write(line.toString());
        rows++;
    }

    /**
     * 여러 행을 쓰고 FLUSH_CHUNK 행마다 flush 한다.
     *
     * @param table 행 목록
     * @throws IOException 기록 실패
     */
    public void writeRows(List<List<String>> table) throws IOException {
        for (int start = 0; start < table.size(); start += FLUSH_CHUNK) {
            int end = Math.min(start + FLUSH_CHUNK, table.size());
            // [GoodCode][CTL-07] 안쪽 루프는 자기 카운터만 증가
            for (int r = start; r < end; r++) {
                writeRow(table.get(r));
            }
            writer.flush();
        }
    }

    /**
     * '#' 으로 시작하는 주석 줄을 쓴다 (엑셀에서 무시되는 설명 줄).
     *
     * @param text 주석 내용
     * @throws IOException 기록 실패
     */
    public void writeComment(String text) throws IOException {
        LineBuffer buffer = new LineBuffer();
        buffer.write("# ");
        buffer.write(text);
        buffer.write(LINE_END);
        buffer.emit();
    }

    public int getRows() {
        return rows;
    }

    public void flush() throws IOException {
        try {
            writer.flush();
        } finally {
            // [BadCode][EXC-01] finally 블록에서 return - flush 중 난 IOException 이 사라진다
            return;
        }
    }

    /**
     * 셀 값을 CSV 규칙에 맞게 감싼다.
     *
     * @param cell 셀 값 (null 이면 빈 칸)
     * @return 이스케이프된 값
     * [BadCode][DOC-01] 선언하지도 던지지도 않는 checked 예외 IOException 을 @throws 로 문서화
     * @throws IOException 셀을 읽을 수 없는 경우
     */
    static String escape(String cell) {
        if (cell == null) {
            return "";
        }
        int n = cell.length();
        int i = 0;
        // [BadCode][BLK-08] 조건식에서만 일하는 빈 for 루프
        for (; i < n && SPECIAL_CHARS.indexOf(cell.charAt(i)) < 0; i++) {
        }
        if (i == n) {
            return cell;
        }
        int capacity = cell.length() + quoteCount(cell) + 2;
        StringBuilder sb = new StringBuilder(capacity);
        sb.append(QUOTE);
        sb.append(cell.replace("\"", "\"\""));
        sb.append(QUOTE);
        return sb.toString();
    }

    private static int quoteCount(String cell) {
        int count = 0;
        int from = 0;
        boolean scanning = true;
        // [BadCode][CTL-08] 루프 안에서 바뀌지 않는 조건 scanning - 내부 return 으로만 끝난다
        while (scanning) {
            int idx = cell.indexOf(QUOTE, from);
            if (idx < 0) {
                return count;
            }
            count++;
            from = idx + 1;
        }
        return count;
    }

    /** 표 데이터를 한 행씩 넘겨주는 반복자. for-each 에도 쓰려고 Iterable 도 구현했다. */
    // [BadCode][COL-10] Iterator 이면서 iterator() 가 this 를 돌려주는 Iterable - 두 번째 순회는 비어 있다
    static final class RowIterator implements Iterator<List<String>>, Iterable<List<String>> {

        private final List<List<String>> table;
        private int position;

        RowIterator(List<List<String>> table) {
            this.table = table;
        }

        @Override
        public boolean hasNext() {
            return position < table.size();
        }

        @Override
        public List<String> next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            List<String> row = table.get(position);
            position++;
            return row;
        }

        @Override
        public Iterator<List<String>> iterator() {
            return this;
        }
    }

    /** 한 줄을 모았다가 바깥 writer 로 내보내는 버퍼. */
    private class LineBuffer extends StringWriter {

        void emit() throws IOException {
            // [BadCode][OOP-12] 한정자 없는 flush() - 바깥 CsvWriter.flush() 가 아니라 상속받은 StringWriter.flush() 가 호출된다
            flush();
            writer.write(getBuffer().toString());
            getBuffer().setLength(0);
        }
    }
}
