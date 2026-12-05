package com.example.board.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.board.config.BoardDefaults;
import com.example.board.support.HtmlSanitizer;
import com.example.board.support.TextUtils;

/**
 * 게시글/댓글 내용 정책: 길이 제한, 금칙어, 링크 수 제한.
 */
@Component
public class ContentPolicy {

    private static final Pattern LINK = Pattern.compile("https?://\\S+");

    // [BadCode][OOP-05] 상수인데 static 없이 final 인스턴스 필드로 선언
    private final int maxLinks = 5;

    private final List<String> bannedWords;
    private Pattern bannedPattern;

    public ContentPolicy() {
        // [BadCode][STR-11] 금칙어 변형(카+폭 없는 공백+지노)을 문자열 리터럴에 그대로 붙여 넣음
        this.bannedWords = new ArrayList<>(List.of("광고문의", "카지노", "대출상담", "카​지노"));
    }

    /**
     * 게시글 제목과 본문을 검사하고 정리된 본문을 돌려준다.
     *
     * @param title   제목
     * @param content 본문 (HTML 허용 안 함)
     * @return 태그가 제거된 본문
     */
    public String checkPost(String title, String content) {
        if (TextUtils.isBlank(title)) {
            throw new InvalidInputException("제목을 입력하세요");
        }
        if (title.length() > BoardDefaults.TITLE_MAX_LENGTH) {
            throw new InvalidInputException("제목이 너무 깁니다");
        }
        String cleaned = HtmlSanitizer.stripTags(content);
        if (cleaned.length() > BoardDefaults.CONTENT_MAX_LENGTH) {
            throw new InvalidInputException("본문이 너무 깁니다");
        }
        checkBannedWords(title);
        checkBannedWords(cleaned);
        // [BadCode][NUM-06][NUM-05] new Boolean(..) 으로 불필요한 래퍼 객체 생성
        Boolean tooManyLinks = new Boolean(exceedsLinks(cleaned, maxLinks));
        if (tooManyLinks) {
            throw new InvalidInputException("링크는 5개까지만 넣을 수 있습니다");
        }
        return cleaned;
    }

    public String checkComment(String content) {
        String cleaned = HtmlSanitizer.collapseWhitespace(HtmlSanitizer.stripTags(content));
        // [BadCode][STR-06] 빈 문자열 검사를 equals("") 로 함
        if (cleaned.equals("")) {
            throw new InvalidInputException("댓글 내용을 입력하세요");
        }
        // [BadCode][STY-02] 부정 연산자 ! 를 두 번 겹쳐 씀
        if (!!(cleaned.length() > BoardDefaults.COMMENT_MAX_LENGTH)) {
            throw new InvalidInputException("댓글이 너무 깁니다");
        }
        checkBannedWords(cleaned);
        return cleaned;
    }

    public void addBannedWord(String word) {
        // [BadCode][NUL-02][NUL-07] null 검사를 || 로 연결해 word 가 null 이면 NPE
        if ((word != null || !word.isBlank()) && !bannedWords.contains(word.strip())) {
            bannedWords.add(word.strip());
            bannedPattern = null;
        }
    }

    public List<String> getBannedWords() {
        // [BadCode][COL-01] 인자 없는 toArray() 로 Object[] 를 받음
        Object[] words = bannedWords.toArray();
        List<String> copy = new ArrayList<>(words.length);
        for (Object word : words) {
            copy.add(String.valueOf(word));
        }
        return Collections.unmodifiableList(copy);
    }

    int countLinks(String text) {
        Matcher matcher = LINK.matcher(text);
        int links = 0;
        // [BadCode][CTL-02] while 본문에 중괄호가 없음
        while (matcher.find())
            links++;
        return links;
    }

    boolean exceedsLinks(String text, int limit) {
        Matcher matcher = LINK.matcher(text);
        int links = 0;
        // [BadCode][BLK-08] 조건식에서 모든 일을 하는 빈 while 문
        while (matcher.find() && ++links <= limit) {
        }
        return links > limit;
    }

    /** 금칙어 정규식. 처음 쓸 때 만든다. */
    Pattern bannedPattern() {
        if (bannedPattern == null) {
            // [BadCode][CON-01] volatile 이 아닌 필드를 더블 체크 락킹으로 지연 초기화
            synchronized (this) {
                if (bannedPattern == null) {
                    bannedPattern = Pattern.compile(
                            bannedWords.stream().map(Pattern::quote).collect(Collectors.joining("|")));
                }
            }
        }
        return bannedPattern;
    }

    private void checkBannedWords(String text) {
        // [BadCode][STR-08] 정규식이 아닌 단순 문자열인데 replaceAll 사용
        String compact = text.replaceAll("nbsp", "").replace(" ", "");
        Matcher matcher = bannedPattern().matcher(compact);
        if (matcher.find()) {
            throw new InvalidInputException(String.format("사용할 수 없는 단어가 포함되어 있습니다: %s", matcher.group()));
        }
    }
}
