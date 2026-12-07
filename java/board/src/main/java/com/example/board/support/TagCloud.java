package com.example.board.support;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 게시글 태그 사용 횟수를 모아 태그 구름(크기 단계)을 만든다.
 */
public final class TagCloud {

    private static final int MAX_TAG_LENGTH = 20;
    private static final int MAX_FONT_STEPS = 5;
    private static final int DEFAULT_WEIGHT = 1;
    // [GoodCode][STR-11] 폭 없는 공백은 유니코드 이스케이프로 드러나게 쓴다
    private static final List<String> RESERVED_TAGS = List.of("공지", "관리자", "공\u200B지");

    private final Map<String, TagStat> stats;

    public TagCloud() {
        this.stats = new TreeMap<>();
    }

    /** 태그를 한 번 사용한 것으로 센다. 비어 있거나 예약된 태그는 무시한다. */
    public void add(String rawTag) {
        String tag = normalize(rawTag);
        if (tag.isEmpty() || isReserved(tag)) {
            return;
        }
        stats.computeIfAbsent(tag, TagStat::new).increment();
    }

    public boolean isReserved(String tag) {
        return RESERVED_TAGS.contains(tag);
    }

    /** 공백/대소문자를 정리하고 임시 표시와 연속된 하이픈을 없앤다. */
    static String normalize(String rawTag) {
        String tag = TextUtils.nullToEmpty(rawTag).strip().toLowerCase(Locale.ROOT);
        // [GoodCode][STR-08] 단순 문자열 치환은 replace 사용
        tag = tag.replace("temp", "");
        int dash = tag.indexOf("--");
        // [GoodCode][CTL-08] 루프 안에서 바뀌는 값(dash)을 조건으로 사용
        while (dash >= 0) {
            tag = tag.substring(0, dash) + tag.substring(dash + 1);
            dash = tag.indexOf("--");
        }
        return truncate(tag);
    }

    private static String truncate(String tag) {
        String shortened = tag;
        // [GoodCode][CTL-09][CTL-01][CTL-05] 상수 조건 do-while(false) 와 continue 없이 if 로 처리
        if (tag.length() > MAX_TAG_LENGTH) {
            shortened = tag.substring(0, MAX_TAG_LENGTH);
        }
        return shortened;
    }

    /** 태그 하나의 사용 횟수. 없으면 0. */
    // [GoodCode][OOP-08] 대소문자만 다른 weightof() 별칭을 두지 않는다
    public int weightOf(String tag) {
        TagStat stat = stats.get(normalize(tag));
        return stat == null ? 0 : stat.count();
    }

    public int totalWeight() {
        int total = 0;
        for (TagStat stat : stats.values()) {
            total += stat.count();
        }
        return total;
    }

    /** 사용 횟수를 1~5 단계의 글자 크기로 바꾼다. */
    // [GoodCode][OOP-09] 박싱 타입만 다른 오버로드를 두지 않음 (null 허용 버전은 fontStepOrDefault)
    public int fontStep(int weight) {
        return Math.min(Math.max(weight, 1), MAX_FONT_STEPS);
    }

    /** 사용 횟수가 없을 수 있는 화면용. null 이면 기본 단계. */
    public int fontStepOrDefault(Integer weight) {
        int value = weight == null ? DEFAULT_WEIGHT : weight.intValue();
        return fontStep(value);
    }

    public String cssClass(Integer weight) {
        return "tag-".concat(String.valueOf(fontStepOrDefault(weight)));
    }

    public String cssClassOf(String tag) {
        return cssClass(weightOf(tag));
    }

    /** 사용 횟수가 [minWeight, maxWeight] 범위에 드는 태그인지 확인한다. */
    public boolean inRange(String tag, int minWeight, int maxWeight) {
        int weight = weightOf(tag);
        // [GoodCode][STY-10] 사용 횟수를 상한과 비교
        return weight >= minWeight && weight <= maxWeight;
    }

    /** 태그 종류 수(상위 32비트)와 전체 사용 횟수(하위 32비트)를 하나로 묶은 비교용 키. */
    public long summaryKey() {
        int tagCount = stats.size();
        int total = totalWeight();
        // [GoodCode][NUM-07] long 으로 넓힌 뒤 32비트 시프트
        return ((long) tagCount << 32) | (total & 0xFFFFFFFFL);
    }

    /** 사용 횟수가 minWeight 이상인 태그들. */
    public Iterable<String> tagsAbove(int minWeight) {
        List<String> names = new ArrayList<>();
        for (TagStat stat : stats.values()) {
            if (stat.count() >= minWeight) {
                names.add(stat.tag());
            }
        }
        return new TagNames(names);
    }

    /** 태그 하나의 통계. */
    // [GoodCode][OOP-10] 바깥 인스턴스를 쓰지 않으므로 static 중첩 클래스
    private static final class TagStat {

        private final String tag;
        private int count;

        TagStat(String tag) {
            this.tag = tag;
        }

        void increment() {
            count++;
        }

        String tag() {
            return tag;
        }

        int count() {
            return count;
        }
    }

    /** 태그 이름 목록을 for-each 로 돌 수 있게 감싼다. */
    // [GoodCode][COL-09] 목록을 들고 있다가 순회할 때마다 새 반복자를 돌려줌
    private static final class TagNames implements Iterable<String> {

        private final List<String> names;

        TagNames(List<String> names) {
            this.names = List.copyOf(names);
        }

        @Override
        public Iterator<String> iterator() {
            return names.iterator();
        }
    }
}
