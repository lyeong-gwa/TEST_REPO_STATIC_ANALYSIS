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
        // [GoodCode][STY-10] 자기 자신과 비교하는 조건 없이 권한 레벨만 비교
        return level >= other.level;
    }

    /** 하루에 쓸 수 있는 게시글 수. */
    public int dailyPostLimit() {
        // [GoodCode][BLK-07][CTL-03] 아무 분기도 없던 빈 switch 제거 (결과는 기존과 동일)
        return level * 10;
    }
}
