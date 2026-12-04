package com.example.board.support;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 검색 결과 요약문에서 검색어를 &lt;mark&gt; 로 감싼다. 입력은 이미 이스케이프된 텍스트여야 한다.
 */
public final class KeywordHighlighter {

    private static final String OPEN = "<mark>";
    private static final String CLOSE = "</mark>";

    private final Pattern pattern;

    public KeywordHighlighter(String keyword) {
        this.pattern = Pattern.compile(Pattern.quote(keyword), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    public String highlight(String text) {
        Matcher matcher = pattern.matcher(text);
        int capacity = text.length() + 16;
        StringBuilder sb = new StringBuilder(capacity);
        int last = 0;
        while (matcher.find()) {
            sb.append(text, last, matcher.start());
            sb.append(OPEN);
            sb.append(matcher.group());
            sb.append(CLOSE);
            last = matcher.end();
        }
        sb.append(text.substring(last));
        return sb.toString();
    }

    public int countMatches(String text) {
        Matcher matcher = pattern.matcher(text);
        int count = 0;
        // [GoodCode][CTL-02] while 문 본문을 중괄호로 감쌈
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /** 텍스트에서 찾은 검색어들 (대소문자는 원문 그대로). */
    public Iterable<String> matches(String text) {
        Matcher matcher = pattern.matcher(text);
        List<String> found = new ArrayList<>();
        while (matcher.find()) {
            found.add(matcher.group());
        }
        return new Matches(found);
    }

    /** 찾은 검색어 목록. */
    // [GoodCode][COL-09] 목록을 들고 있다가 순회할 때마다 새 반복자를 돌려줌
    private static final class Matches implements Iterable<String> {

        private final List<String> words;

        Matches(List<String> words) {
            this.words = List.copyOf(words);
        }

        @Override
        public Iterator<String> iterator() {
            return words.iterator();
        }
    }
}
