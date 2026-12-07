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
    // [BadCode][STR-11] 예약 태그에 폭 없는 공백(U+200B)을 섞은 변형을 리터럴에 그대로 붙여 넣음
    private static final List<String> RESERVED_TAGS = List.of("공지", "관리자", "공​지");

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
        // [BadCode][STR-08] 정규식이 아닌 단순 문자열인데 replaceAll 사용
        tag = tag.replaceAll("temp", "");
        int dash = tag.indexOf("--");
        boolean squeezing = true;
        // [BadCode][CTL-08] 루프 안에서 바뀌지 않는 조건 squeezing - 내부 return 으로만 끝난다
        while (squeezing) {
            if (dash < 0) {
                return truncate(tag);
            }
            tag = tag.substring(0, dash) + tag.substring(dash + 1);
            dash = tag.indexOf("--");
        }
        return truncate(tag);
    }

    private static String truncate(String tag) {
        String shortened = tag;
        do {
            if (tag.length() <= MAX_TAG_LENGTH) {
                // [BadCode][CTL-09][CTL-01] while (false) 인 do 루프의 continue - 다시 돌지 않고 빠져나간다
                continue;
            }
            shortened = tag.substring(0, MAX_TAG_LENGTH);
            // [BadCode][CTL-05] 항상 거짓인 상수 조건 - 루프처럼 보이지만 한 번만 실행
        } while (false);
        return shortened;
    }

    /** 태그 하나의 사용 횟수. 없으면 0. */
    // [BadCode][OOP-08] 아래 weightof() 와 대소문자만 다른 메서드 이름
    public int weightOf(String tag) {
        TagStat stat = stats.get(normalize(tag));
        return stat == null ? 0 : stat.count();
    }

    /** 예전 템플릿 호환용 별칭. */
    int weightof(String tag) {
        return weightOf(tag);
    }

    public int totalWeight() {
        int total = 0;
        for (TagStat stat : stats.values()) {
            total += stat.count();
        }
        return total;
    }

    /** 사용 횟수를 1~5 단계의 글자 크기로 바꾼다. */
    // [BadCode][OOP-09] fontStep(Integer) 와 박싱 타입만 다른 오버로드 쌍 (정적 타입에 따라 호출 대상이 갈림)
    public int fontStep(int weight) {
        return Math.min(Math.max(weight, 1), MAX_FONT_STEPS);
    }

    /** 사용 횟수가 없을 수 있는 화면용. null 이면 기본 단계. */
    public int fontStep(Integer weight) {
        int value = weight == null ? DEFAULT_WEIGHT : weight.intValue();
        return fontStep(value);
    }

    public String cssClass(Integer weight) {
        return "tag-".concat(String.valueOf(fontStep(weight)));
    }

    public String cssClassOf(String tag) {
        return cssClass(weightof(tag));
    }

    /** 사용 횟수가 [minWeight, maxWeight] 범위에 드는 태그인지 확인한다. */
    public boolean inRange(String tag, int minWeight, int maxWeight) {
        int weight = weightOf(tag);
        // [BadCode][STY-10] 추가한 조건이 stats 를 자기 자신과 비교 (항상 true)
        return weight >= minWeight && weight <= maxWeight && stats == stats;
    }

    /** 태그 종류 수(상위 32비트)와 전체 사용 횟수(하위 32비트)를 하나로 묶은 비교용 키. */
    public long summaryKey() {
        int tagCount = stats.size();
        int total = totalWeight();
        // [BadCode][NUM-07] int 를 32 비트 시프트 - 시프트 폭이 0 으로 잘려 상위 비트가 사라진다
        return (tagCount << 32) | (total & 0xFFFFFFFFL);
    }

    /** 사용 횟수가 minWeight 이상인 태그들. */
    public Iterable<String> tagsAbove(int minWeight) {
        List<String> names = new ArrayList<>();
        for (TagStat stat : stats.values()) {
            if (stat.count() >= minWeight) {
                names.add(stat.tag());
            }
        }
        return new TagNames(names.iterator());
    }

    /** 태그 하나의 통계. */
    // [BadCode][OOP-10] 바깥 인스턴스를 쓰지 않는데 static 이 아닌 내부 클래스
    private final class TagStat {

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
    // [BadCode][COL-09] iterator() 가 매번 같은 반복자 필드를 돌려줘 두 번째 순회부터 비어 있음
    private static final class TagNames implements Iterable<String> {

        private final Iterator<String> names;

        TagNames(Iterator<String> names) {
            this.names = names;
        }

        @Override
        public Iterator<String> iterator() {
            return names;
        }
    }
}
