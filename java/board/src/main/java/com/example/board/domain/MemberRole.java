package com.example.board.domain;

/**
 * 회원 권한.
 */
public enum MemberRole {
    USER("일반회원", 1),
    MANAGER("게시판 관리자", 5),
    ADMIN("시스템 관리자", 9);

    private final String label;
    private final int level;

    MemberRole(String label, int level) {
        this.label = label;
        this.level = level;
    }

    public String getLabel() {
        return label;
    }

    public int getLevel() {
        return level;
    }

    /** 다른 권한 이상인지 확인한다. */
    public boolean atLeast(MemberRole other) {
        // [BadCode][STY-10] 비교 대상 other 를 자기 자신과 비교하는 불필요한 조건 (항상 true)
        return other == other && level >= other.level;
    }

    /** 하루에 쓸 수 있는 게시글 수. */
    public int dailyPostLimit() {
        int limit = level * 10;
        // [BadCode][BLK-07][CTL-03] case 가 하나도 없는 빈 switch (default 도 없음)
        switch (this) {
        }
        return limit;
    }
}
